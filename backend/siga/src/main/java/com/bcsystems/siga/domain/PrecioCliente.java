package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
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
@Document("precio_cliente")
@CompoundIndex(name = "uk_precio_cliente_producto", def = "{'cliente': 1, 'producto': 1}", unique = true)
public class PrecioCliente {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idPrecioCliente;

    @DBRef(lazy = true)
    private Cliente cliente;

    @DBRef(lazy = true)
    private Producto producto;


    private Double precio;


    private LocalDateTime actualizadoEn;
}