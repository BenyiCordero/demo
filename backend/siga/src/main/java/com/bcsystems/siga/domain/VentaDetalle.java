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
@Document("venta_detalle")
public class VentaDetalle {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idVentaDetalle;

    @DBRef(lazy = true)
    private Venta venta;

    @DBRef(lazy = true)
    private Producto producto;


    private String descripcion;


    private java.math.BigDecimal cantidad;


    private Double precioUnitario;


    private Double subtotal;


    private String atributosText;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("venta.idVenta")
    @Indexed
    private Integer ventaIdVenta;

    @RefValue("producto.idProducto")
    @Indexed
    private Integer productoIdProducto;
}
