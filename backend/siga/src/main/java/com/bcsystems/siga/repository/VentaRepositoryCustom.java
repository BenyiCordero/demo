package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Venta;
import com.bcsystems.siga.domain.en.EstadoVenta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface VentaRepositoryCustom {

    Page<Venta> listarConFiltros(Integer idSucursal, Integer idCaja, EstadoVenta estado,
                                 LocalDateTime fechaInicio, LocalDateTime fechaFin, Pageable pageable);
}
