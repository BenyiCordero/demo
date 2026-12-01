package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import com.bcsystems.siga.domain.en.TipoPromocion;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("promocion")
public class Promocion {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idPromocion;


    private String nombre;


    private String descripcion;

    private TipoPromocion tipo;


    private Double descuentoPorcentaje;

    private Double precioSugerido;


    private Double precioFinal;


    private Integer idProducto;


    private Boolean activo;


    private LocalDateTime fechaInicio;

    private LocalDateTime fechaFin;

    @CreatedDate

    private LocalDateTime fechaCreacion;

    @ReadOnlyProperty
    @DocumentReference(lazy = true, lookup = "{ 'promocion.$id' : ?#{#self._id} }")
    @Builder.Default
    private List<PromocionDetalle> detalles = new ArrayList<>();
}
