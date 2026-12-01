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
@Document("abono_pago")
public class AbonoPago {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idAbonoPago;

    @DBRef(lazy = true)
    private Abono abono;

    @DBRef(lazy = true)
    private TipoPago tipoPago;


    private Double monto;


    private String referencia;
}