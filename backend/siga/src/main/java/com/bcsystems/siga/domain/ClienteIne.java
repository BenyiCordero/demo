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
@Document("cliente_ine")
public class ClienteIne {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idClienteIne;

    @Indexed(unique = true)
    @DBRef(lazy = true)
    private Cliente cliente;


    private String urlFotoFrontal;


    private String urlFotoTrasera;


    private String nombreArchivoFrontal;


    private String nombreArchivoTrasera;


    private LocalDateTime subidoEn;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("cliente.idCliente")
    @Indexed
    private Integer clienteIdCliente;
}
