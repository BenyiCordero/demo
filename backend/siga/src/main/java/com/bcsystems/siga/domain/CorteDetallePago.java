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
@Document("corte_detalle_pago")
public class CorteDetallePago {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCorteDetalle;

    @DBRef(lazy = true)
    private CorteCaja corte;

    @DBRef(lazy = true)
    private TipoPago tipoPago;


    private Double monto;

    private Double montoReal;
}
