package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
@Document("cuenta_financiera")
public class CuentaFinanciera {
    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCuenta;


    private String nombre;


    private String tipo;


    @Builder.Default
    private Double saldo = 0.0;


    @Builder.Default
    private Boolean activa = true;
}
