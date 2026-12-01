package com.bcsystems.siga.domain;

import org.springframework.data.annotation.Version;
import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("producto")
public class Producto {
    @Id
    private String id;

    /** Bloqueo optimista: evita pisar saldos/stock si dos peticiones modifican el mismo documento. */
    @Version
    private Long version;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idProducto;

    @Indexed(unique = true)
    private String sku;


    private String nombre;


    private String descripcion;


    private Double precioBase;

    @Builder.Default

    private java.math.BigDecimal stockActual = java.math.BigDecimal.ZERO;


    private java.math.BigDecimal stockMinimo;

    private java.math.BigDecimal stockMaximo;

    private Double costoPromedio;

    @DBRef(lazy = true)
    private Categoria categoria;

    @Builder.Default

    private String unidadMedida = "UNIDAD";

    @Builder.Default

    private Boolean activo = true;

    @CreatedDate

    private LocalDateTime fechaCreacion;

    @LastModifiedDate

    private LocalDateTime fechaActualizacion;

    @ReadOnlyProperty
    @DocumentReference(lazy = true, lookup = "{ 'producto.$id' : ?#{#self._id} }")
    @Builder.Default
    private List<InventarioSucursal> inventarioSucursales = new ArrayList<>();

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("categoria.idCategoria")
    @Indexed
    private Integer categoriaIdCategoria;
}
