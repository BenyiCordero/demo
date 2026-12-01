package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.CajaEstado;
import com.bcsystems.siga.domain.en.TipoCaja;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("caja")
public class Caja {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCaja;


    private String nombre;

    @Builder.Default
    private TipoCaja tipo = TipoCaja.NORMAL;

    @DBRef(lazy = true)
    private Sucursal sucursal;

    private CajaEstado estado;


    private Double saldoActual;

    private LocalDateTime fechaApertura;

    private LocalDateTime fechaCierre;


    private Boolean activa;
}
