package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("promocion_detalle")
public class PromocionDetalle {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idPromocionDetalle;

    @DBRef(lazy = true)
    private Promocion promocion;

    @DBRef(lazy = true)
    private Producto producto;


    @Builder.Default
    private Integer cantidad = 1;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("promocion.idPromocion")
    @Indexed
    private Integer promocionIdPromocion;
}
