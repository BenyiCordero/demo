package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.MovimientoCaja;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoCajaRepository extends SigaRepository<MovimientoCaja> {
    List<MovimientoCaja> findByCajaIdCajaOrderByFechaDesc(Integer idCaja);
    List<MovimientoCaja> findByCajaIdCajaAndFechaBetweenOrderByFechaDesc(
            Integer idCaja, LocalDateTime inicio, LocalDateTime fin);
}
