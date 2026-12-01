package com.bcsystems.siga.domain;

import org.springframework.data.annotation.Version;
import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.EstadoCredito;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("credito")
public class Credito {

    @Id
    private String id;

    /** Bloqueo optimista: evita pisar saldos/stock si dos peticiones modifican el mismo documento. */
    @Version
    private Long version;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCredito;

    @Indexed(unique = true, sparse = true)
    private String folio;

    @Indexed(unique = true)
    @DBRef(lazy = true)
    private Venta venta;

    @DBRef(lazy = true)
    private Cliente cliente;


    private Double montoOriginal;


    private Double saldoPendiente;


    private Integer plazoMeses;

    private Double porcentajeInteres;


    private LocalDateTime fechaVencimiento;

    private EstadoCredito estado;


    private LocalDateTime fechaCreacion;

    @DBRef(lazy = true)
    private Persona usuario;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("venta.idVenta")
    @Indexed
    private Integer ventaIdVenta;

    @RefValue("cliente.idCliente")
    @Indexed
    private Integer clienteIdCliente;
}
