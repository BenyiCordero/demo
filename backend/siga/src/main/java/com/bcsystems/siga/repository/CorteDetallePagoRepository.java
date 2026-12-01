package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.CorteDetallePago;

import java.util.List;

public interface CorteDetallePagoRepository extends SigaRepository<CorteDetallePago> {

    List<CorteDetallePago> findByCorteIdCorte(Integer idCorte);
}
