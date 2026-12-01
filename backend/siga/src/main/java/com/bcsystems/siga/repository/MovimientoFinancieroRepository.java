package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.MovimientoFinanciero;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.Optional;

public interface MovimientoFinancieroRepository extends SigaRepository<MovimientoFinanciero>, MovimientoFinancieroRepositoryCustom {
    boolean existsByOrigenAndIdOrigen(String origen, Integer idOrigen);
    Optional<MovimientoFinanciero> findFirstByOrigenAndIdOrigenOrderByIdMovimientoAsc(String origen, Integer idOrigen);
}
