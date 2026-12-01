package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.TipoMovimientoCaja;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("movimiento_caja")
public class MovimientoCaja {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idMovimientoCaja;

    @DBRef(lazy = true)
    private Caja caja;

    private TipoMovimientoCaja tipo;


    private Double monto;


    private String motivo;

    @DBRef(lazy = true)
    private Persona usuario;


    private LocalDateTime fecha;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;
}
