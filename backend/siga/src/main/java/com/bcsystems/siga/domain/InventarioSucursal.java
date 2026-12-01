package com.bcsystems.siga.domain;

import org.springframework.data.annotation.Version;
import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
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
@Document("inventario_sucursal")
@CompoundIndex(name = "uk_inventario_producto_sucursal", def = "{'productoIdProducto': 1, 'sucursalIdSucursal': 1}", unique = true)
public class InventarioSucursal {

    @Id
    private String id;

    /** Bloqueo optimista: evita pisar saldos/stock si dos peticiones modifican el mismo documento. */
    @Version
    private Long version;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idInventarioSucursal;

    @DBRef(lazy = true)
    private Producto producto;

    @DBRef(lazy = true)
    private Sucursal sucursal;


    private java.math.BigDecimal stock;


    private java.math.BigDecimal stockMinimo;


    private java.math.BigDecimal stockMaximo;

    @LastModifiedDate

    private LocalDateTime fechaActualizacion;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("producto.idProducto")
    @Indexed
    private Integer productoIdProducto;

    @RefValue("sucursal.idSucursal")
    @Indexed
    private Integer sucursalIdSucursal;
}
