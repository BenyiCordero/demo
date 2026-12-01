package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Promocion;
import com.bcsystems.siga.domain.en.TipoPromocion;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class PromocionRepositoryCustomImpl implements PromocionRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Promocion> listarConFiltros(TipoPromocion tipo, Boolean activo, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "tipo", tipo);
        Q.eq(c, "activo", activo);
        return Q.page(mongo, Q.and(c), pageable, Sort.by(Sort.Direction.DESC, "fechaCreacion"), Promocion.class);
    }
}
