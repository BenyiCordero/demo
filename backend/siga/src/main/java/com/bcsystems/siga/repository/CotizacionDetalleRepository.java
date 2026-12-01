package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.CotizacionDetalle;
import com.bcsystems.siga.repository.support.SigaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CotizacionDetalleRepository extends SigaRepository<CotizacionDetalle> {

    List<CotizacionDetalle> findByCotizacionIdCotizacion(Integer idCotizacion);

    void deleteByCotizacionIdCotizacion(Integer idCotizacion);
}
