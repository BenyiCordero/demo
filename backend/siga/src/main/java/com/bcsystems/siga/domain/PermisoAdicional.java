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
@Document("persona_permiso_adicional")
public class PermisoAdicional {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idPermisoAdicional;

    @DBRef(lazy = true)
    private Persona persona;

    @DBRef
    private Permiso permiso;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("persona.idPersona")
    @Indexed
    private Integer personaIdPersona;
}
