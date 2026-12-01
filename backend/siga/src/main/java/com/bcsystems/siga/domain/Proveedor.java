package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("proveedor")
public class Proveedor {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idProveedor;


    private String nombre;


    private String rfc;


    private String telefono;


    private String email;


    private String direccion;


    private String contactoNombre;

    @Builder.Default

    private Boolean activo = true;

    @CreatedDate

    private LocalDateTime fechaCreacion;

    @LastModifiedDate

    private LocalDateTime fechaActualizacion;
}
