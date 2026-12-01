package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("configuracion")
public class Configuracion {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idConfiguracion;

    @Indexed(unique = true)
    private String clave;


    private String valor;


    private String descripcion;

    private LocalDateTime actualizadaEn;
}