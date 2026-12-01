package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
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
@Document("categoria")
public class Categoria {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCategoria;

    @Indexed(unique = true)
    private String nombre;


    private String descripcion;

    @Builder.Default

    private Boolean activo = true;

    @CreatedDate

    private LocalDateTime fechaCreacion;
}
