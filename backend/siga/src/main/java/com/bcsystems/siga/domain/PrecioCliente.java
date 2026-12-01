package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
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
@CompoundIndex(name = "uk_precio_cliente_producto", def = "{'clienteIdCliente': 1, 'productoIdProducto': 1}", unique = true)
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

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("cliente.idCliente")
    @Indexed
    private Integer clienteIdCliente;

    @RefValue("producto.idProducto")
    @Indexed
    private Integer productoIdProducto;
}
