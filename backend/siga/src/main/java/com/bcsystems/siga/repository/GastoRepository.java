package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Gasto;
import com.bcsystems.siga.domain.en.EstadoGasto;

import java.time.LocalDateTime;
import java.util.List;

public interface GastoRepository extends SigaRepository<Gasto> {
    List<Gasto> findByCajaIdCajaOrderByFechaCreacionDesc(Integer idCaja);
    List<Gasto> findByEstadoOrderByFechaCreacionDesc(EstadoGasto estado);
    long countByCajaIdCajaAndEstado(Integer idCaja, EstadoGasto estado);
    List<Gasto> findAllByOrderByFechaCreacionDesc();
    List<Gasto> findByCajaIdCajaAndFechaAutorizacionBetweenOrderByFechaAutorizacionAsc(
            Integer idCaja, LocalDateTime inicio, LocalDateTime fin);
}
