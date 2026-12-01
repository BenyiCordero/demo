package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Recepcion;

import java.util.List;
import java.util.Optional;

public interface RecepcionRepository extends SigaRepository<Recepcion>, RecepcionRepositoryCustom {

    boolean existsByFolio(String folio);

    Optional<Recepcion> findByFolio(String folio);
}
