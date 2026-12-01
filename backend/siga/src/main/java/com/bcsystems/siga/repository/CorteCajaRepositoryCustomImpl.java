package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.CorteCaja;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class CorteCajaRepositoryCustomImpl implements CorteCajaRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<CorteCaja> listarConFiltros(Integer idSucursal, Integer idCaja,
                                            LocalDateTime fechaInicio, LocalDateTime fechaFin, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "cajaSucursalIdSucursal", idSucursal);
        Q.eq(c, "cajaIdCaja", idCaja);
        Q.gte(c, "fechaCierre", fechaInicio);
        Q.lte(c, "fechaCierre", fechaFin);
        return Q.page(mongo, Q.and(c), pageable, Sort.by(Sort.Direction.DESC, "fechaCierre"), CorteCaja.class);
    }
}
