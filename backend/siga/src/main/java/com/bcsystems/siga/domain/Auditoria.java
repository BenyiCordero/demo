package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.AccionAuditoria;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("auditoria")
public class Auditoria {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idAuditoria;


    private String entidad;

    private Integer entidadId;

    private AccionAuditoria accion;


    private String usuario;


    private LocalDateTime fecha;


    private String detalle;


    private String referencia;


    private java.math.BigDecimal cantidad;

    private java.math.BigDecimal stockAnterior;

    private java.math.BigDecimal stockNuevo;
}
