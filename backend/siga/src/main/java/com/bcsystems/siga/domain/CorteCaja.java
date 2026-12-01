package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("corte_caja")
public class CorteCaja {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCorte;

    @DBRef(lazy = true)
    private Caja caja;


    private Double saldoInicial;


    private Double totalVentas;


    private Double totalVentasContado;


    private Double totalVentasCredito;


    private Double totalIngresos;


    private Double totalEgresos;


    private Double totalAbonos;


    private Double saldoFinalContado;


    private LocalDateTime fechaApertura;


    private LocalDateTime fechaCierre;

    @DBRef(lazy = true)
    private Persona usuario;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;

    @RefValue("caja.sucursal.idSucursal")
    @Indexed
    private Integer cajaSucursalIdSucursal;
}
