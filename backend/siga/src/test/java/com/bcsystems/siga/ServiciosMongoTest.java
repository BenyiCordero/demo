package com.bcsystems.siga;

import com.bcsystems.siga.domain.*;
import com.bcsystems.siga.dto.*;
import com.bcsystems.siga.domain.en.TipoPromocion;
import com.bcsystems.siga.repository.*;
import com.bcsystems.siga.service.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Flujos de negocio de extremo a extremo (servicios reales + transacciones de Mongo).
 * Requiere MongoDB como replica set (docker-compose.mongo.yml). Usa una base temporal (con los datos semilla del arranque) que borra al terminar.
 */
@SpringBootTest(properties = {
        "spring.mongodb.uri=${test.mongodb.uri:mongodb://127.0.0.1:27018/siga-test-servicios?replicaSet=rs0&directConnection=true}",
        "application.security.jwt.secret-key=dGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3Q="
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ServiciosMongoTest {

    @Autowired CajaService cajaService;
    @Autowired CategoriaService categoriaService;
    @Autowired ProductoService productoService;
    @Autowired ClienteService clienteService;
    @Autowired ReservaProductoService reservaService;
    @Autowired VentaService ventaService;
    @Autowired CreditoService creditoService;
    @Autowired CotizacionService cotizacionService;
    @Autowired RecepcionService recepcionService;
    @Autowired PromocionService promocionService;
    @Autowired PersonaService personaService;
    @Autowired SucursalRepository sucursalRepository;
    @Autowired PersonaRepository personaRepository;
    @Autowired TipoPagoRepository tipoPagoRepository;
    @Autowired PermisoRepository permisoRepository;
    @Autowired RolRepository rolRepository;
    @Autowired CotizacionDetalleRepository cotizacionDetalleRepository;
    @Autowired PromocionDetalleRepository promocionDetalleRepository;
    @Autowired RecepcionDetalleRepository recepcionDetalleRepository;
    @Autowired InventarioSucursalRepository inventarioRepository;
    @Autowired ProductoRepository productoRepository;
    @Autowired CajaRepository cajaRepository;
    @Autowired ClienteRepository clienteRepository;

    static Integer idSucursal, idCaja, idProducto, idCliente, idTipoPago, idRol;

    @AfterAll
    static void borrar(@Autowired MongoTemplate mongo) {
        SecurityContextHolder.clearContext();
        mongo.getDb().drop();
    }

    private BigDecimal stockSucursal() {
        return inventarioRepository.findByProductoIdProductoAndSucursalIdSucursal(idProducto, idSucursal).orElseThrow().getStock();
    }

    private BigDecimal stockGlobal() {
        return productoRepository.findById(idProducto).orElseThrow().getStockActual();
    }

    private double saldoCaja() {
        return cajaRepository.findById(idCaja).orElseThrow().getSaldoActual();
    }

    private VentaRequest venta(String tipo, double total, double pagoEfectivo, Integer cliente, Double montoCredito) {
        return new VentaRequest(idCaja, cliente, tipo, 1, total, 0.0, total, null, 3, 0.0,
                List.of(new VentaDetalleRequest(idProducto, null, new BigDecimal("2"), total / 2, total, null)),
                pagoEfectivo > 0 ? List.of(new VentaPagoRequest(idTipoPago, pagoEfectivo, null)) : List.of(),
                false, montoCredito);
    }

    @Test @Order(1)
    void preparacion() {
        Rol rol = rolRepository.save(Rol.builder().nombre("TESTER").esSistema(false).activo(true).build());
        idRol = rol.getIdRol();
        personaRepository.save(Persona.builder().nombre("Test").apellido("User").usuario("tester").activa(true).rol(rol).build());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("tester", null, List.of()));

        idSucursal = sucursalRepository.save(Sucursal.builder().nombre("Matriz").activa(true).build()).getIdSucursal();
        idTipoPago = tipoPagoRepository.findByActivoTrueOrderByNombreAsc().get(0).getIdTipoPago();

        CajaResponse caja = cajaService.crear(new CajaRequest("Caja test", idSucursal, "NORMAL"));
        idCaja = caja.idCaja();
        assertThat(caja.idSucursal()).isEqualTo(idSucursal);
        assertThat(cajaService.abrirCaja(idCaja, new AperturaCajaRequest(100.0)).saldoActual()).isEqualTo(100.0);

        Integer idCategoria = categoriaService.crear(new CategoriaRequest(null, "Telas", "d", true)).idCategoria();
        ProductoResponse p = productoService.crear(new ProductoRequest(null, "Rollo", "d", 100.0, 40.0, idCategoria, "METRO", true,
                List.of(new InventarioSucursalRequest(idSucursal, new BigDecimal("20"), new BigDecimal("1"), new BigDecimal("50")))));
        idProducto = p.idProducto();
        assertThat(p.stockActual()).isEqualByComparingTo("20");
        assertThat(stockSucursal()).isEqualByComparingTo("20");

        ClienteResponse c = clienteService.crear(new ClienteRequest("Ana", "López", null, "5551234", null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, true, 10000.0));
        idCliente = c.idCliente();
    }

    @Test @Order(2)
    void ventaContadoDescuentaStockYSumaCaja() {
        reservaService.reservar(idCaja, idProducto, new BigDecimal("2"));
        VentaResponse v = ventaService.crear(venta("CONTADO", 200.0, 200.0, null, null));

        assertThat(v.idVenta()).isPositive();
        assertThat(v.detalles()).hasSize(1);
        assertThat(stockSucursal()).isEqualByComparingTo("18");
        assertThat(stockGlobal()).isEqualByComparingTo("18");
        assertThat(saldoCaja()).isEqualTo(300.0);
        assertThat(ventaService.obtenerPorId(v.idVenta()).detalles()).hasSize(1);
        assertThat(ventaService.listarPorCaja(idCaja)).hasSize(1);
        assertThat(ventaService.listar(idSucursal, null, "COMPLETADA", null, null, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(1);
    }

    @Test @Order(3)
    void cancelarVentaRestituyeStockYCaja() {
        Integer idVenta = ventaService.listarPorCaja(idCaja).get(0).idVenta();
        ventaService.solicitarCancelacion(idVenta, "error de captura");
        String codigo = ventaService.generarCodigo(idVenta).codigo();
        VentaResponse cancelada = ventaService.cancelar(idVenta, new CancelarVentaRequest(codigo));

        assertThat(cancelada.estado()).isEqualTo("CANCELADA");
        assertThat(stockSucursal()).isEqualByComparingTo("20");
        assertThat(stockGlobal()).isEqualByComparingTo("20");
        assertThat(saldoCaja()).isEqualTo(100.0);
    }

    @Test @Order(4)
    void ventaACreditoYAbono() {
        reservaService.reservar(idCaja, idProducto, new BigDecimal("2"));
        VentaResponse v = ventaService.crear(venta("CREDITO", 200.0, 50.0, idCliente, 150.0));
        assertThat(v.estado()).isEqualTo("COMPLETADA");
        assertThat(clienteRepository.findById(idCliente).orElseThrow().getSaldoActual()).isEqualTo(150.0);
        assertThat(saldoCaja()).isEqualTo(150.0);

        List<CreditoResponse> creditos = creditoService.listarCreditosPorCliente(idCliente);
        assertThat(creditos).hasSize(1);
        CreditoResponse credito = creditos.get(0);
        assertThat(credito.saldoPendiente()).isEqualTo(150.0);

        AbonoResponse abono = creditoService.registrarAbono(new AbonoRequest(credito.idCredito(), 50.0, "PARCIAL", idTipoPago, idCaja,
                List.of(new AbonoPagoRequest(idTipoPago, 50.0, null))));
        assertThat(abono.idAbono()).isPositive();
        assertThat(creditoService.estadoCuenta(credito.idCredito()).credito().saldoPendiente()).isEqualTo(100.0);
        assertThat(clienteRepository.findById(idCliente).orElseThrow().getSaldoActual()).isEqualTo(100.0);
        assertThat(saldoCaja()).isEqualTo(200.0);
        assertThat(creditoService.listarMovimientosPorCliente(idCliente)).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test @Order(5)
    void cotizacionGuardaYReemplazaDetalles() {
        CotizacionRequest req = new CotizacionRequest(idCliente, "DHL", false, 0.0, 1, 7, "CONTADO", null, 0.0, "n",
                List.of(new CotizacionRequest.Detalle(idProducto, new BigDecimal("2"), 10.0),
                        new CotizacionRequest.Detalle(idProducto, new BigDecimal("1"), 10.0)));
        CotizacionResponse c = cotizacionService.crear(req);
        assertThat(c.detalles()).hasSize(2);
        assertThat(cotizacionService.obtenerPorId(c.idCotizacion()).detalles()).hasSize(2);
        assertThat(cotizacionDetalleRepository.findByCotizacionIdCotizacion(c.idCotizacion())).hasSize(2);

        CotizacionResponse act = cotizacionService.actualizar(c.idCotizacion(), new CotizacionRequest(idCliente, "DHL", false, 0.0, 1, 7,
                "CONTADO", null, 0.0, "n", List.of(new CotizacionRequest.Detalle(idProducto, new BigDecimal("5"), 10.0))));
        assertThat(act.detalles()).hasSize(1);
        assertThat(cotizacionService.obtenerPorId(c.idCotizacion()).detalles()).hasSize(1);
        assertThat(cotizacionDetalleRepository.findByCotizacionIdCotizacion(c.idCotizacion())).hasSize(1);
        assertThat(cotizacionService.convertirAVenta(c.idCotizacion()).estado()).isEqualTo("CONVERTIDA");
    }

    @Test @Order(6)
    void recepcionAumentaYEliminaRestauraStock() {
        BigDecimal antes = stockGlobal();
        RecepcionResponse r = recepcionService.crear(new RecepcionRequest(idSucursal, null, idTipoPago, "n",
                List.of(new RecepcionDetalleRequest(idProducto, new BigDecimal("5"), 40.0))));
        assertThat(r.detalles()).hasSize(1);
        assertThat(recepcionDetalleRepository.findByRecepcionIdRecepcion(r.idRecepcion())).hasSize(1); // persistido sin cascada
        assertThat(stockGlobal()).isEqualByComparingTo(antes.add(new BigDecimal("5")));
        assertThat(stockSucursal()).isEqualByComparingTo(antes.add(new BigDecimal("5")));
        assertThat(recepcionService.listar(null, idSucursal)).hasSize(1);

        recepcionService.eliminar(r.idRecepcion());
        assertThat(stockGlobal()).isEqualByComparingTo(antes);
        assertThat(recepcionDetalleRepository.findByRecepcionIdRecepcion(r.idRecepcion())).isEmpty();
    }

    @Test @Order(7)
    void promocionComboReemplazaDetalles() {
        PromocionResponse p = promocionService.crear(new PromocionRequest("Combo", "d", TipoPromocion.COMBO, 10.0, null, null, null, true,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(5),
                List.of(new PromocionDetalleRequest(idProducto, 1), new PromocionDetalleRequest(idProducto, 2))));
        assertThat(p.detalles()).hasSize(2);
        assertThat(promocionDetalleRepository.findAll()).hasSize(2);

        PromocionResponse act = promocionService.actualizar(p.idPromocion(), new PromocionRequest("Combo", "d", TipoPromocion.COMBO, 10.0, null, null,
                null, true, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(5),
                List.of(new PromocionDetalleRequest(idProducto, 3))));
        assertThat(act.detalles()).hasSize(1);
        assertThat(promocionDetalleRepository.findAll()).hasSize(1);
        assertThat(promocionService.obtenerPorId(p.idPromocion()).detalles()).hasSize(1);
        assertThat(promocionService.listarActivas()).hasSize(1);
    }

    @Test @Order(8)
    void personaConPermisosAdicionales() {
        Permiso permiso = permisoRepository.save(Permiso.builder().clave("X_TEST").nombre("x").modulo("m").activo(true).build());
        PersonaResponse p = personaService.crear(new PersonaRequest("Eva", "Ruiz", "eva", "secreto123", idRol, List.of(permiso.getIdPermiso()), true));
        assertThat(personaService.obtenerPorId(p.idPersona()).permisosAdicionales()).containsExactly(permiso.getIdPermiso());
        PersonaResponse act = personaService.actualizar(p.idPersona(), new PersonaRequest("Eva", "Ruiz", "eva", null, idRol, List.of(), true));
        assertThat(personaService.obtenerPorId(act.idPersona()).permisosAdicionales()).isEmpty();
        assertThat(personaService.listar(true, "ruiz", PageRequest.of(0, 5)).getTotalElements()).isEqualTo(1);
    }

    @Test @Order(9)
    void corteDeCaja() {
        CorteResponse preview = cajaService.previewCorte(idCaja);
        assertThat(preview.totalVentas()).isNotNull();
        CorteResponse corte = cajaService.realizarCorte(idCaja);
        assertThat(corte.idCorte()).isPositive();
        assertThat(cajaService.obtenerPorId(idCaja).estado()).isEqualTo("CERRADA"); // el corte cierra la caja
    }

    @Test @Order(10)
    void conflictoConcurrenteSeDetectaConVersion() {
        Producto a = productoRepository.findById(idProducto).orElseThrow();
        Producto b = productoRepository.findById(idProducto).orElseThrow();
        a.setNombre("A");
        productoRepository.save(a);
        b.setNombre("B");
        assertThatThrownBy(() -> productoRepository.save(b))
                .isInstanceOf(org.springframework.dao.OptimisticLockingFailureException.class);
    }
}
