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
@Document("sucursal")
public class Sucursal {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idSucursal;


    private String nombre;


    private String direccion;


    private String telefono;


    private Boolean activa;
}
