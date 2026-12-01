package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.PromocionDetalle;
import org.springframework.stereotype.Repository;

@Repository
public interface PromocionDetalleRepository extends SigaRepository<PromocionDetalle> {
    void deleteByPromocionIdPromocion(Integer idPromocion);
}
