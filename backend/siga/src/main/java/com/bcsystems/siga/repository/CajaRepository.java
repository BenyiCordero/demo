package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Caja;

import java.util.List;

public interface CajaRepository extends SigaRepository<Caja> {
    List<Caja> findByActivaTrueOrderByNombre();
    List<Caja> findBySucursalIdSucursalAndActivaTrue(Integer idSucursal);
}
