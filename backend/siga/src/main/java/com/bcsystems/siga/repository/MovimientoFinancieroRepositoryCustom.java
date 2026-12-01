package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.MovimientoFinanciero;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface MovimientoFinancieroRepositoryCustom {

    Page<MovimientoFinanciero> buscar(Integer idCuenta, String tipo, String categoria,
                                      LocalDateTime inicio, LocalDateTime fin, Pageable pageable);
}
