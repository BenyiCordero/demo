package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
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
@Document("recepcion")
public class Recepcion {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idRecepcion;

    @Indexed(unique = true)
    private String folio;

    @DBRef(lazy = true)
    private Proveedor proveedor;

    @DBRef(lazy = true)
    private Sucursal sucursal;

    @DBRef(lazy = true)
    private Persona usuario;


    private java.math.BigDecimal totalMetros;


    private String nota;

    @CreatedDate

    private LocalDateTime fechaRecepcion;

    @Builder.Default
    @ReadOnlyProperty
    @DocumentReference(lazy = true, lookup = "{ 'recepcion.$id' : ?#{#self._id} }")
    private List<RecepcionDetalle> detalles = new ArrayList<>();

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("proveedor.idProveedor")
    @Indexed
    private Integer proveedorIdProveedor;

    @RefValue("sucursal.idSucursal")
    @Indexed
    private Integer sucursalIdSucursal;
}
