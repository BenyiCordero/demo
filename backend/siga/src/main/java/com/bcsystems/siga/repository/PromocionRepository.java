package com.bcsystems.siga.repository;

import org.springframework.data.mongodb.repository.Query;
import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Promocion;
import com.bcsystems.siga.domain.en.TipoPromocion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PromocionRepository extends SigaRepository<Promocion>, PromocionRepositoryCustom {

    List<Promocion> findByActivoTrueAndFechaInicioBeforeAndFechaFinAfterOrFechaFinIsNull(
            LocalDateTime now, LocalDateTime now2);

    List<Promocion> findByTipoAndActivoTrue(TipoPromocion tipo);

    @Query("{ 'activo' : true, 'fechaInicio' : { $lte : ?0 }, $or : [ { 'fechaFin' : null }, { 'fechaFin' : { $gte : ?0 } } ] }")
    List<Promocion> findActivas(LocalDateTime now);
}
