package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("permiso")
public class Permiso {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idPermiso;

    @Indexed(unique = true)
    private String clave;


    private String nombre;


    private String descripcion;


    private String modulo;


    private Boolean activo;
}