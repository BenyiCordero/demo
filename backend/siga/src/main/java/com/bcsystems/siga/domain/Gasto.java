package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.EstadoGasto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("gasto")
public class Gasto {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idGasto;

    @DBRef(lazy = true)
    private Caja caja;


    private String descripcion;


    private Double monto;

    @DBRef(lazy = true)
    private Persona usuario;

    @DBRef(lazy = true)
    private Persona autorizador;

    private EstadoGasto estado;


    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaAutorizacion;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;
}
