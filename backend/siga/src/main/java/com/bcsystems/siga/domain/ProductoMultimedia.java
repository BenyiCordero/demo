package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
@Document("producto_multimedia")
@CompoundIndex(name = "idx_producto_multimedia_producto_orden", def = "{'productoIdProducto': 1, 'orden': 1}")
public class ProductoMultimedia {
    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idMultimedia;

    @DBRef(lazy = true)
    private Producto producto;


    private String tipo;


    private String url;


    private String nombreArchivo;

    @Builder.Default

    private Boolean esPrincipal = false;

    @Builder.Default

    private Integer orden = 0;

    @CreatedDate

    private LocalDateTime fechaSubida;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("producto.idProducto")
    @Indexed
    private Integer productoIdProducto;
}
