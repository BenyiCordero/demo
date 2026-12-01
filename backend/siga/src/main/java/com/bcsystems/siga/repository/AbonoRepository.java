package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Abono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AbonoRepository extends SigaRepository<Abono> {

    List<Abono> findByCreditoIdCreditoOrderByFechaDesc(Integer idCredito);

    List<Abono> findByCajaIdCajaAndFechaBetweenOrderByFechaDesc(Integer idCaja, LocalDateTime inicio, LocalDateTime fin);

    Optional<Abono> findFirstByCreditoClienteIdClienteOrderByFechaDesc(Integer idCliente);

    default Optional<LocalDateTime> findMaxFechaByCliente(Integer idCliente) {
        return findFirstByCreditoClienteIdClienteOrderByFechaDesc(idCliente).map(Abono::getFecha);
    }
}
