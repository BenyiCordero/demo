package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("rol")
public class Rol {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idRol;

    @Indexed(unique = true)
    private String nombre;


    private String descripcion;


    private Boolean esSistema;


    private Boolean activo;

    @DBRef
    @Builder.Default
    private List<Permiso> permisos = new ArrayList<>();
}