package com.bcsystems.siga.domain;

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
@Document("venta_pago")
public class VentaPago {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idVentaPago;

    @DBRef(lazy = true)
    private Venta venta;

    @DBRef(lazy = true)
    private TipoPago tipoPago;


    private Double monto;


    private String referencia;
}
