package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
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
@Document("reserva_producto")
@CompoundIndex(name = "uk_reserva_caja_producto", def = "{'cajaIdCaja': 1, 'idProducto': 1}", unique = true)
public class ReservaProducto {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idReserva;

    @DBRef(lazy = true)
    private Caja caja;


    private Integer idProducto;


    private java.math.BigDecimal cantidad;


    private LocalDateTime fechaReserva;


    private LocalDateTime expiraEn;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("caja.idCaja")
    @Indexed
    private Integer cajaIdCaja;

    @RefValue("caja.sucursal.idSucursal")
    @Indexed
    private Integer cajaSucursalIdSucursal;
}
