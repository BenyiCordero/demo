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
@Document("carrito_item_rapido")
public class CarritoItemRapido {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idItemRapido;

    @DBRef(lazy = true)
    private Caja caja;


    private String descripcion;


    private Double precioVenta;


    private Double precioCompra;


    private java.math.BigDecimal cantidad;


    private LocalDateTime fechaAgregado;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;
}
