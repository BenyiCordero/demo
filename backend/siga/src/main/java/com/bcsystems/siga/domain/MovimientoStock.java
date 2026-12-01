package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.TipoMovimiento;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("movimiento_stock")
public class MovimientoStock {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idMovimiento;

    @DBRef(lazy = true)
    private Producto producto;

    @DBRef(lazy = true)
    private Sucursal sucursal;

    private TipoMovimiento tipoMovimiento;


    private java.math.BigDecimal cantidad;


    private java.math.BigDecimal stockAnterior;


    private java.math.BigDecimal stockNuevo;


    private String referencia;


    private String usuario;


    private String observacion;

    @CreatedDate

    private LocalDateTime fechaMovimiento;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("producto.idProducto")
    @Indexed
    private Integer productoIdProducto;

    @RefValue("sucursal.idSucursal")
    @Indexed
    private Integer sucursalIdSucursal;
}
