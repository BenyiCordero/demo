package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.MovimientoStock;
import com.bcsystems.siga.domain.en.TipoMovimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoStockRepositoryCustom {

    Page<MovimientoStock> buscarConFiltros(Integer idProducto, Integer idSucursal, TipoMovimiento tipo,
                                           LocalDateTime fechaInicio, LocalDateTime fechaFin, Pageable pageable);

    List<MovimientoStock> buscarMovimientosPorFechas(Integer idSucursal, LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
