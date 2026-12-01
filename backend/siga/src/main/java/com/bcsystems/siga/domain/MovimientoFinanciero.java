package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
@Document("movimiento_financiero")
@CompoundIndexes({
    @CompoundIndex(name = "idx_fin_fecha", def = "{'fecha': 1}"),
    @CompoundIndex(name = "idx_fin_origen", def = "{'origen': 1, 'idOrigen': 1}")
})
public class MovimientoFinanciero {
    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idMovimiento;

    @DBRef(lazy = true)
    private CuentaFinanciera cuenta;

    @DBRef(lazy = true)
    private TipoPago tipoPago;


    private String tipo;


    private String categoria;


    private Double monto;


    private String origen;


    private Integer idOrigen;


    private String descripcion;

    @DBRef(lazy = true)
    private Persona usuario;

    @DBRef(lazy = true)
    private Sucursal sucursal;


    private LocalDateTime fecha;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("cuenta.idCuenta")
    @Indexed
    private Integer cuentaIdCuenta;
}
