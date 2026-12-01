package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Factura;
import com.bcsystems.siga.domain.en.EstadoFactura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface FacturaRepositoryCustom {

    /** Búsqueda con filtros opcionales (texto en folio, receptor o RFC; estado; cliente; rango de fechas). */
    Page<Factura> buscar(String texto, EstadoFactura estado, Integer idCliente,
                         LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    long contar(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin);

    BigDecimal sumarTotal(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin);

    BigDecimal sumarIva(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin);
}
