package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.EstadoVenta;
import com.bcsystems.siga.domain.en.TipoVenta;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("venta")
public class Venta {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idVenta;

    @DBRef(lazy = true)
    private Caja caja;

    @DBRef(lazy = true)
    private Cliente cliente;

    @DBRef(lazy = true)
    private Persona usuario;

    private TipoVenta tipoVenta;


    private Integer precioSeleccionado;


    private Double subtotal;


    private Double descuento;


    private Double total;

    private EstadoVenta estado;


    private String nota;


    private String motivoCancelacion;


    private String folioPagare;

    @DBRef(lazy = true)
    private Persona solicitanteCancelacion;

    @DBRef(lazy = true)
    private Persona autorizadorCancelacion;

    private LocalDateTime fechaSolicitudCancelacion;

    private LocalDateTime fechaAutorizacionCancelacion;


    private String codigoAutorizacion;

    private LocalDateTime fechaGeneracionCodigo;


    private String generoAutorizacion;


    private LocalDateTime fecha;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;

    @RefValue("caja.sucursal.idSucursal")
    @Indexed
    private Integer cajaSucursalIdSucursal;
}
