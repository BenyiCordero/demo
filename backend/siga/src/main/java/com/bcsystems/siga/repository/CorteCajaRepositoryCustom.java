package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.CorteCaja;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface CorteCajaRepositoryCustom {

    Page<CorteCaja> listarConFiltros(Integer idSucursal, Integer idCaja,
                                     LocalDateTime fechaInicio, LocalDateTime fechaFin, Pageable pageable);
}
