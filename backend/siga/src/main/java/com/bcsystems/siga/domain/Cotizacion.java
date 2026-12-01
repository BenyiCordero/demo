package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import com.bcsystems.siga.domain.en.EstadoCotizacion;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("cotizacion")
public class Cotizacion {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idCotizacion;

    @DBRef(lazy = true)
    private Cliente cliente;

    @DBRef(lazy = true)
    private Persona usuario;


    private String paqueteria;


    private Boolean cobraEnvio = false;

    private Double montoEnvio = 0.0;


    @Builder.Default
    private Integer precioSeleccionado = 1;


    private Integer diasVigencia;


    private Double total;


    private String nota;


    @Builder.Default
    private String tipoVenta = "CONTADO";

    private Integer plazoMeses;

    @Builder.Default
    private Double porcentajeInteres = 0.0;

    private EstadoCotizacion estado;


    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaExpiracion;

    @ReadOnlyProperty
    @DocumentReference(lazy = true, lookup = "{ 'cotizacion.$id' : ?#{#self._id} }")
    @Builder.Default
    private List<CotizacionDetalle> detalles = new ArrayList<>();

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("cliente.idCliente")
    @Indexed
    private Integer clienteIdCliente;
}
