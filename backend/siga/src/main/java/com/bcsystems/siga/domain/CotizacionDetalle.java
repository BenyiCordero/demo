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
@Document("cotizacion_detalle")
public class CotizacionDetalle {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idDetalle;

    @DBRef(lazy = true)
    private Cotizacion cotizacion;

    @DBRef(lazy = true)
    private Producto producto;


    private java.math.BigDecimal cantidad;


    private Double precioUnitario;


    private Double subtotal;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("cotizacion.idCotizacion")
    @Indexed
    private Integer cotizacionIdCotizacion;
}
