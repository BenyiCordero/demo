package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.TipoAbono;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("abono")
public class Abono {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idAbono;

    @DBRef(lazy = true)
    private Credito credito;


    private Double monto;

    private TipoAbono tipo;


    private LocalDateTime fecha;

    @DBRef(lazy = true)
    private Persona usuario;

    @DBRef(lazy = true)
    private TipoPago tipoPago;

    @DBRef(lazy = true)
    private Caja caja;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("credito.idCredito")
    @Indexed
    private Integer creditoIdCredito;

    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;

    @RefValue("credito.cliente.idCliente")
    @Indexed
    private Integer creditoClienteIdCliente;
}
