package com.bcsystems.siga.domain;

import org.springframework.data.annotation.Version;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("cliente")
public class Cliente {

    @Id
    private String id;

    /** Bloqueo optimista: evita pisar saldos/stock si dos peticiones modifican el mismo documento. */
    @Version
    private Long version;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCliente;


    private String nombre;


    private String apellidoPaterno;


    private String apellidoMaterno;


    private String telefono;


    private String codigoPais;


    private String whatsapp;


    private String empresa;


    private String regimenFiscal;


    private String cp;


    private String direccion;


    private String calle;


    private String numExt;


    private String numInt;


    private String colonia;


    private String municipio;


    private String estado;


    private String rfc;


    private String representanteLegal;


    private String direccionEntrega;

    private Boolean tieneCredito;

    private Double limiteCredito;

    private Double saldoActual;

    private Boolean enListaNegra;

    private LocalDateTime fechaListaNegra;


    private String motivoListaNegra;


    private Boolean activo;


    private LocalDateTime fechaRegistro;
}
