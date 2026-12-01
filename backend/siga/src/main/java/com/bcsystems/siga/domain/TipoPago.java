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
@Document("tipo_pago")
public class TipoPago {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idTipoPago;


    private String nombre;


    private Boolean activo;

    @DBRef(lazy = true)
    private CuentaFinanciera cuentaFinanciera;
}
