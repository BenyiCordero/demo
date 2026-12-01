package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.MovimientoCredito;

import java.util.List;

public interface MovimientoCreditoRepository extends SigaRepository<MovimientoCredito> {

    List<MovimientoCredito> findByCreditoIdCreditoOrderByFechaDesc(Integer idCredito);

    List<MovimientoCredito> findByCreditoClienteIdClienteOrderByFechaDesc(Integer idCliente);
}
