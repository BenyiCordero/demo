package com.bcsystems.siga.service.impl;

import com.bcsystems.siga.domain.*;
import com.bcsystems.siga.domain.en.EstadoFactura;
import com.bcsystems.siga.domain.en.EstadoVenta;
import com.bcsystems.siga.domain.en.TipoVenta;
import com.bcsystems.siga.dto.*;
import com.bcsystems.siga.exception.InvalidEntryException;
import com.bcsystems.siga.exception.NotFoundException;
import com.bcsystems.siga.mongo.SequenceGeneratorService;
import com.bcsystems.siga.repository.*;
import com.bcsystems.siga.service.AuditoriaService;
import com.bcsystems.siga.service.ConfiguracionService;
import com.bcsystems.siga.service.FacturaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Facturas internas: documento fiscal propio del sistema, ligado a una venta, con desglose de IVA.
 * No timbra ante el SAT.
 */
@Service
@RequiredArgsConstructor
public class FacturaServiceImpl implements FacturaService {

    /** RFC genérico para ventas sin cliente identificado. */
    static final String RFC_PUBLICO_GENERAL = "XAXX010101000";
    private static final Pattern RFC = Pattern.compile("^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$");
    private static final Pattern CP = Pattern.compile("^\\d{5}$");
    private static final Pattern SERIE = Pattern.compile("^[A-Z0-9]{1,5}$");

    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;
    private final VentaDetalleRepository ventaDetalleRepository;
    private final VentaPagoRepository ventaPagoRepository;
    private final PersonaRepository personaRepository;
    private final ConfiguracionService configuracionService;
    private final SequenceGeneratorService sequences;
    private final AuditoriaService auditoriaService;

    // ------------------------------------------------------------------ emitir

    @Override
    @Transactional
    public FacturaResponse crear(FacturaRequest request) {
        Emisor emisor = emisor();
        Venta venta = ventaRepository.findById(request.idVenta())
                .orElseThrow(() -> new NotFoundException("Venta no encontrada"));
        if (venta.getEstado() != EstadoVenta.COMPLETADA) {
            throw new InvalidEntryException("Solo se pueden facturar ventas completadas");
        }
        facturaRepository.findFirstByVentaIdVentaAndEstado(venta.getIdVenta(), EstadoFactura.EMITIDA)
                .ifPresent(f -> {
                    throw new InvalidEntryException("La venta #" + venta.getIdVenta()
                            + " ya tiene la factura " + f.getFolioTexto() + " vigente. Cancélala para emitir otra");
                });
        List<VentaDetalle> detalles = ventaDetalleRepository.findByVentaIdVenta(venta.getIdVenta());
        if (detalles.isEmpty()) {
            throw new InvalidEntryException("La venta no tiene productos que facturar");
        }

        Receptor receptor = receptor(request, venta, emisor);
        Importes imp = calcular(venta, detalles);

        String serie = emisor.serie();
        int folio = sequences.next("factura_" + serie);

        Factura factura = Factura.builder()
                .serie(serie)
                .folio(folio)
                .folioTexto(serie + "-" + String.format("%06d", folio))
                .venta(venta)
                .cliente(venta.getCliente())
                .usuario(personaActual())
                .fecha(LocalDateTime.now())
                .emisorNombre(emisor.nombre()).emisorRfc(emisor.rfc())
                .emisorRegimen(emisor.regimen()).emisorCp(emisor.cp())
                .receptorNombre(receptor.nombre()).receptorRfc(receptor.rfc())
                .receptorRegimen(receptor.regimen()).receptorCp(receptor.cp())
                .receptorDomicilio(receptor.domicilio())
                .conceptos(imp.conceptos())
                .subtotal(imp.subtotal().doubleValue())
                .descuento(imp.descuento().doubleValue())
                .tasaIva(emisor.tasaIva().multiply(BigDecimal.valueOf(100)).doubleValue())
                .iva(imp.iva().doubleValue())
                .total(imp.total().doubleValue())
                .metodoPago(venta.getTipoVenta() == TipoVenta.CREDITO ? "PPD" : "PUE")
                .formaPago(formaPago(venta))
                .nota(blankToNull(request.nota()))
                .estado(EstadoFactura.EMITIDA)
                .build();
        factura = facturaRepository.save(factura);

        auditoriaService.registrar("Factura", factura.getIdFactura(), "CREACION", nombreUsuario(),
                "Factura " + factura.getFolioTexto() + " de la venta #" + venta.getIdVenta()
                        + " por $" + String.format("%.2f", factura.getTotal()));
        return toResponse(factura);
    }

    // ----------------------------------------------------------------- consulta

    @Override
    public FacturaResponse obtener(Integer idFactura) {
        return toResponse(buscar(idFactura));
    }

    @Override
    public List<FacturaResponse> listarPorVenta(Integer idVenta) {
        return facturaRepository.findByVentaIdVentaOrderByFechaDesc(idVenta).stream().map(this::toResponse).toList();
    }

    @Override
    public Page<FacturaResponse> listar(String texto, String estado, Integer idCliente,
                                        LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return facturaRepository.buscar(texto, parseEstado(estado), idCliente, inicio, fin, pageable)
                .map(this::toResponse);
    }

    @Override
    public FacturaStatsResponse stats(LocalDateTime inicio, LocalDateTime fin) {
        return new FacturaStatsResponse(
                facturaRepository.contar(EstadoFactura.EMITIDA, inicio, fin),
                facturaRepository.contar(EstadoFactura.CANCELADA, inicio, fin),
                facturaRepository.sumarTotal(EstadoFactura.EMITIDA, inicio, fin).doubleValue(),
                facturaRepository.sumarIva(EstadoFactura.EMITIDA, inicio, fin).doubleValue());
    }

    // --------------------------------------------------------------- cancelar

    @Override
    @Transactional
    public FacturaResponse cancelar(Integer idFactura, String motivo) {
        Factura factura = buscar(idFactura);
        if (factura.getEstado() != EstadoFactura.EMITIDA) {
            throw new InvalidEntryException("La factura " + factura.getFolioTexto() + " ya está cancelada");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new InvalidEntryException("El motivo de cancelación es obligatorio");
        }
        String usuario = nombreUsuario();
        factura.setEstado(EstadoFactura.CANCELADA);
        factura.setMotivoCancelacion(motivo.trim());
        factura.setFechaCancelacion(LocalDateTime.now());
        factura.setCanceladaPor(usuario);
        factura = facturaRepository.save(factura);

        auditoriaService.registrar("Factura", idFactura, "CANCELACION", usuario,
                "Factura " + factura.getFolioTexto() + " cancelada: " + factura.getMotivoCancelacion());
        return toResponse(factura);
    }

    // --------------------------------------------------------------- cálculo

    private record Importes(List<FacturaConcepto> conceptos, BigDecimal subtotal, BigDecimal descuento,
                            BigDecimal iva, BigDecimal total) {}

    /**
     * Desglosa el IVA. Si los precios ya lo incluyen (lo normal en mostrador) el total de la factura
     * es exactamente el de la venta y el IVA se obtiene por diferencia; si no, el IVA se suma.
     * Los redondeos de cada renglón se ajustan en el último para que todo cuadre al centavo.
     */
    private Importes calcular(Venta venta, List<VentaDetalle> detalles) {
        BigDecimal tasa = tasaIva();
        boolean incluyen = preciosIncluyenIva();
        BigDecimal divisor = incluyen ? BigDecimal.ONE.add(tasa) : BigDecimal.ONE;

        List<FacturaConcepto> conceptos = new ArrayList<>();
        BigDecimal sumaImportes = BigDecimal.ZERO;
        BigDecimal sumaBruta = BigDecimal.ZERO;
        for (VentaDetalle d : detalles) {
            BigDecimal cantidad = d.getCantidad() != null ? d.getCantidad() : BigDecimal.ONE;
            BigDecimal bruto = money(d.getSubtotal());
            BigDecimal importe = bruto.divide(divisor, 2, RoundingMode.HALF_UP);
            BigDecimal unitario = money(d.getPrecioUnitario()).divide(divisor, 2, RoundingMode.HALF_UP);
            Producto p = d.getProducto();
            conceptos.add(FacturaConcepto.builder()
                    .sku(p != null ? p.getSku() : null)
                    .descripcion(descripcion(d, p))
                    .unidad(p != null && p.getUnidadMedida() != null ? p.getUnidadMedida() : "UNIDAD")
                    .cantidad(cantidad)
                    .valorUnitario(unitario.doubleValue())
                    .importe(importe.doubleValue())
                    .build());
            sumaImportes = sumaImportes.add(importe);
            sumaBruta = sumaBruta.add(bruto);
        }

        BigDecimal descuentoBruto = money(venta.getDescuento());
        BigDecimal totalBruto = venta.getTotal() != null ? money(venta.getTotal()) : sumaBruta.subtract(descuentoBruto);
        BigDecimal descuento = descuentoBruto.divide(divisor, 2, RoundingMode.HALF_UP);

        BigDecimal baseNeta;
        BigDecimal iva;
        BigDecimal total;
        if (incluyen) {
            total = totalBruto;
            baseNeta = total.divide(divisor, 2, RoundingMode.HALF_UP);
            iva = total.subtract(baseNeta);
        } else {
            baseNeta = totalBruto;
            iva = baseNeta.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
            total = baseNeta.add(iva);
        }
        BigDecimal subtotal = baseNeta.add(descuento);

        // el último renglón absorbe la diferencia de redondeo
        BigDecimal diferencia = subtotal.subtract(sumaImportes);
        if (diferencia.signum() != 0 && !conceptos.isEmpty()) {
            FacturaConcepto ultimo = conceptos.get(conceptos.size() - 1);
            BigDecimal ajustado = BigDecimal.valueOf(ultimo.getImporte()).add(diferencia).setScale(2, RoundingMode.HALF_UP);
            ultimo.setImporte(ajustado.doubleValue());
            if (ultimo.getCantidad() != null && ultimo.getCantidad().signum() != 0) {
                ultimo.setValorUnitario(ajustado.divide(ultimo.getCantidad(), 2, RoundingMode.HALF_UP).doubleValue());
            }
        }
        return new Importes(conceptos, subtotal, descuento, iva, total);
    }

    // ----------------------------------------------------- emisor y receptor

    private record Emisor(String nombre, String rfc, String regimen, String cp, String serie, BigDecimal tasaIva) {}

    private record Receptor(String nombre, String rfc, String regimen, String cp, String domicilio) {}

    private Emisor emisor() {
        String nombre = configuracionService.getValor("facturaRazonSocial", "").trim();
        String rfc = configuracionService.getValor("facturaRfc", "").trim().toUpperCase();
        if (nombre.isEmpty() || rfc.isEmpty()) {
            throw new InvalidEntryException(
                    "Captura la razón social y el RFC del emisor en Configuración antes de facturar");
        }
        if (!RFC.matcher(rfc).matches()) {
            throw new InvalidEntryException("El RFC del emisor configurado no es válido: " + rfc);
        }
        String serie = configuracionService.getValor("facturaSerie", "A").trim().toUpperCase();
        if (!SERIE.matcher(serie).matches()) {
            throw new InvalidEntryException("La serie de facturas debe tener de 1 a 5 letras o números");
        }
        return new Emisor(nombre, rfc,
                configuracionService.getValor("facturaRegimen", "").trim(),
                configuracionService.getValor("facturaCp", "").trim(),
                serie, tasaIva());
    }

    private Receptor receptor(FacturaRequest req, Venta venta, Emisor emisor) {
        Cliente cliente = venta.getCliente();
        String rfc = blankToNull(req.receptorRfc());
        if (rfc != null) {
            rfc = rfc.trim().toUpperCase();
            String nombre = blankToNull(req.receptorNombre());
            if (nombre == null && cliente != null) nombre = nombreCliente(cliente);
            if (nombre == null) throw new InvalidEntryException("El nombre o razón social del receptor es obligatorio");
            return new Receptor(nombre, validarRfc(rfc),
                    firstNonBlank(req.receptorRegimen(), cliente != null ? cliente.getRegimenFiscal() : null),
                    validarCp(firstNonBlank(req.receptorCp(), cliente != null ? cliente.getCp() : null)),
                    cliente != null ? domicilio(cliente) : null);
        }
        if (cliente != null) {
            String rfcCliente = blankToNull(cliente.getRfc());
            if (rfcCliente == null) {
                throw new InvalidEntryException("El cliente " + nombreCliente(cliente)
                        + " no tiene RFC. Captúralo en Clientes o indícalo al emitir la factura");
            }
            return new Receptor(firstNonBlank(req.receptorNombre(), nombreCliente(cliente)),
                    validarRfc(rfcCliente.trim().toUpperCase()),
                    firstNonBlank(req.receptorRegimen(), cliente.getRegimenFiscal()),
                    validarCp(firstNonBlank(req.receptorCp(), cliente.getCp())),
                    domicilio(cliente));
        }
        return new Receptor("PÚBLICO EN GENERAL", RFC_PUBLICO_GENERAL, "616", emisor.cp(), null);
    }

    private String validarRfc(String rfc) {
        if (!RFC.matcher(rfc).matches()) {
            throw new InvalidEntryException("El RFC \"" + rfc + "\" no es válido (12 caracteres para empresas, 13 para personas)");
        }
        return rfc;
    }

    private String validarCp(String cp) {
        if (cp == null) return null;
        if (!CP.matcher(cp.trim()).matches()) {
            throw new InvalidEntryException("El código postal del receptor debe tener 5 dígitos");
        }
        return cp.trim();
    }

    private String nombreCliente(Cliente c) {
        if (c.getEmpresa() != null && !c.getEmpresa().isBlank()) return c.getEmpresa().trim();
        return java.util.stream.Stream.of(c.getNombre(), c.getApellidoPaterno(), c.getApellidoMaterno())
                .filter(s -> s != null && !s.isBlank()).map(String::trim)
                .collect(java.util.stream.Collectors.joining(" "));
    }

    private String domicilio(Cliente c) {
        List<String> partes = new ArrayList<>();
        String calle = java.util.stream.Stream.of(c.getCalle(), c.getNumExt(), c.getNumInt())
                .filter(s -> s != null && !s.isBlank()).map(String::trim)
                .collect(java.util.stream.Collectors.joining(" "));
        if (!calle.isBlank()) partes.add(calle);
        for (String s : new String[]{c.getColonia(), c.getMunicipio(), c.getEstado()}) {
            if (s != null && !s.isBlank()) partes.add(s.trim());
        }
        if (partes.isEmpty() && c.getDireccion() != null && !c.getDireccion().isBlank()) partes.add(c.getDireccion().trim());
        return partes.isEmpty() ? null : String.join(", ", partes);
    }

    // --------------------------------------------------------------- utilidades

    private BigDecimal tasaIva() {
        double pct = configuracionService.getValorDouble("ivaTasa", 16.0);
        if (pct < 0 || pct > 100) throw new InvalidEntryException("La tasa de IVA configurada no es válida");
        return BigDecimal.valueOf(pct).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
    }

    private boolean preciosIncluyenIva() {
        return Boolean.parseBoolean(configuracionService.getValor("preciosIncluyenIva", "true").trim());
    }

    private String formaPago(Venta venta) {
        Set<String> formas = new LinkedHashSet<>();
        for (VentaPago p : ventaPagoRepository.findByVentaIdVenta(venta.getIdVenta())) {
            if (p.getTipoPago() != null && p.getTipoPago().getNombre() != null) formas.add(p.getTipoPago().getNombre());
        }
        if (formas.isEmpty()) return venta.getTipoVenta() == TipoVenta.CREDITO ? "Por definir (crédito)" : "No especificada";
        return String.join(", ", formas);
    }

    private String descripcion(VentaDetalle d, Producto p) {
        if (p != null && p.getNombre() != null) return p.getNombre();
        return d.getDescripcion() != null && !d.getDescripcion().isBlank() ? d.getDescripcion() : "Concepto";
    }

    private static BigDecimal money(Double v) {
        return v == null ? BigDecimal.ZERO : BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String firstNonBlank(String a, String b) {
        String x = blankToNull(a);
        return x != null ? x : blankToNull(b);
    }

    private EstadoFactura parseEstado(String estado) {
        if (estado == null || estado.isBlank()) return null;
        try {
            return EstadoFactura.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Estado de factura no válido: " + estado);
        }
    }

    private Factura buscar(Integer idFactura) {
        return facturaRepository.findById(idFactura)
                .orElseThrow(() -> new NotFoundException("Factura no encontrada"));
    }

    private String nombreUsuario() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "SISTEMA";
    }

    private Persona personaActual() {
        return personaRepository.findByUsuario(nombreUsuario())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
    }

    private FacturaResponse toResponse(Factura f) {
        Persona u = f.getUsuario();
        String usuario = u == null ? null : (u.getNombre() + (u.getApellido() != null ? " " + u.getApellido() : "")).trim();
        List<FacturaConceptoResponse> conceptos = f.getConceptos() == null ? List.of() : f.getConceptos().stream()
                .map(c -> new FacturaConceptoResponse(c.getSku(), c.getDescripcion(), c.getUnidad(),
                        c.getCantidad(), c.getValorUnitario(), c.getImporte())).toList();
        return new FacturaResponse(f.getIdFactura(), f.getSerie(), f.getFolio(), f.getFolioTexto(),
                f.getVentaIdVenta(), f.getClienteIdCliente(), usuario, f.getFecha(),
                f.getEmisorNombre(), f.getEmisorRfc(), f.getEmisorRegimen(), f.getEmisorCp(),
                f.getReceptorNombre(), f.getReceptorRfc(), f.getReceptorRegimen(), f.getReceptorCp(),
                f.getReceptorDomicilio(), conceptos, f.getSubtotal(), f.getDescuento(), f.getTasaIva(),
                f.getIva(), f.getTotal(), f.getMetodoPago(), f.getFormaPago(), f.getNota(),
                f.getEstado().name(), f.getMotivoCancelacion(), f.getFechaCancelacion(), f.getCanceladaPor());
    }
}
