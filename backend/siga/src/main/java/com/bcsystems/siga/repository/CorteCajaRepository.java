package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.CorteCaja;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CorteCajaRepository extends SigaRepository<CorteCaja>, CorteCajaRepositoryCustom {
    Optional<CorteCaja> findTopByCajaIdCajaOrderByFechaCierreDesc(Integer idCaja);
}
