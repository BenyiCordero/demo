package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("persona")
public class Persona {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idPersona;


    private String nombre;


    private String apellido;

    @DBRef
    private Rol rol;


    private Boolean activa;

    @CreatedDate

    private LocalDateTime fechaRegistro;

    @Indexed(unique = true)
    private String usuario;


    private String password;

    @ReadOnlyProperty
    @DocumentReference(lazy = true, lookup = "{ 'persona.$id' : ?#{#self._id} }")
    @Builder.Default
    private List<PermisoAdicional> permisosAdicionales = new ArrayList<>();

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("rol.idRol")
    @Indexed
    private Integer rolIdRol;
}
