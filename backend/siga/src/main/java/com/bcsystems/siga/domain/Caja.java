package com.bcsystems.siga.domain;

import org.springframework.data.annotation.Version;
import com.bcsystems.siga.mongo.RefValue;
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

    /** Bloqueo optimista: evita pisar saldos/stock si dos peticiones modifican el mismo documento. */
    @Version
    private Long version;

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

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("sucursal.idSucursal")
    @Indexed
    private Integer sucursalIdSucursal;
}
