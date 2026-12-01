package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.TipoMovimientoCredito;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("movimiento_credito")
public class MovimientoCredito {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idMovimiento;

    @DBRef(lazy = true)
    private Credito credito;

    private TipoMovimientoCredito tipo;


    private Double monto;


    private Double saldoAnterior;


    private Double saldoNuevo;


    private String descripcion;


    private LocalDateTime fecha;

    @DBRef(lazy = true)
    private Persona usuario;

    @DBRef(lazy = true)
    private TipoPago tipoPago;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("credito.idCredito")
    @Indexed
    private Integer creditoIdCredito;

    @RefValue("credito.cliente.idCliente")
    @Indexed
    private Integer creditoClienteIdCliente;
}
