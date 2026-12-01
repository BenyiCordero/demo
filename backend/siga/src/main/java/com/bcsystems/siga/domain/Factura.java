package com.bcsystems.siga.domain;

import com.bcsystems.siga.domain.en.EstadoFactura;
import com.bcsystems.siga.mongo.AutoIncrement;
import com.bcsystems.siga.mongo.RefValue;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Factura interna emitida a partir de una venta.
 * <p>
 * Guarda una copia fija (snapshot) del emisor, del receptor y de los conceptos: una factura no
 * cambia aunque después se edite el cliente, el producto o la configuración.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("factura")
@CompoundIndex(name = "uk_factura_serie_folio", def = "{'serie': 1, 'folio': 1}", unique = true)
public class Factura {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idFactura;

    private String serie;
    private Integer folio;
    /** Serie y folio con ceros a la izquierda, p. ej. A-000012 (sirve para buscar). */
    @Indexed
    private String folioTexto;

    @DBRef(lazy = true)
    private Venta venta;

    @DBRef(lazy = true)
    private Cliente cliente;

    @DBRef(lazy = true)
    private Persona usuario;

    private LocalDateTime fecha;

    // --- Emisor (copia al emitir) ---
    private String emisorNombre;
    private String emisorRfc;
    private String emisorRegimen;
    private String emisorCp;

    // --- Receptor (copia al emitir) ---
    private String receptorNombre;
    private String receptorRfc;
    private String receptorRegimen;
    private String receptorCp;
    private String receptorDomicilio;

    @Builder.Default
    private List<FacturaConcepto> conceptos = new ArrayList<>();

    /** Suma de importes antes de IVA y antes de descuento. */
    private Double subtotal;
    /** Descuento antes de IVA. */
    private Double descuento;
    private Double tasaIva;
    private Double iva;
    private Double total;

    /** PUE: pago en una sola exhibición. PPD: pago en parcialidades o diferido (venta a crédito). */
    private String metodoPago;
    private String formaPago;
    private String nota;

    private EstadoFactura estado;
    private String motivoCancelacion;
    private LocalDateTime fechaCancelacion;
    private String canceladaPor;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("venta.idVenta")
    @Indexed
    private Integer ventaIdVenta;

    @RefValue("cliente.idCliente")
    @Indexed
    private Integer clienteIdCliente;
}
