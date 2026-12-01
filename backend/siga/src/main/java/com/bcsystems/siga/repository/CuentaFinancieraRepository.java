package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.CuentaFinanciera;
import java.util.List;

public interface CuentaFinancieraRepository extends SigaRepository<CuentaFinanciera> {
    List<CuentaFinanciera> findByActivaTrueOrderByNombreAsc();
}
