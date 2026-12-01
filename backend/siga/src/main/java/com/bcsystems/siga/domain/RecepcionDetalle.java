package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("recepcion_detalle")
public class RecepcionDetalle {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idRecepcionDetalle;

    @DBRef(lazy = true)
    private Recepcion recepcion;

    @DBRef(lazy = true)
    private Producto producto;


    private java.math.BigDecimal metros;


    private Double precioCompra;


    private Double subtotal;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("recepcion.idRecepcion")
    @Indexed
    private Integer recepcionIdRecepcion;

    @RefValue("recepcion.sucursal.idSucursal")
    @Indexed
    private Integer recepcionSucursalIdSucursal;
}
