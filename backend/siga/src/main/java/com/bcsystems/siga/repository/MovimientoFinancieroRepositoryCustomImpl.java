package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.MovimientoFinanciero;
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
public class MovimientoFinancieroRepositoryCustomImpl implements MovimientoFinancieroRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<MovimientoFinanciero> buscar(Integer idCuenta, String tipo, String categoria,
                                             LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "cuentaIdCuenta", idCuenta);
        Q.eq(c, "tipo", tipo);
        Q.eq(c, "categoria", categoria);
        Q.gte(c, "fecha", inicio);
        Q.lte(c, "fecha", fin);
        return Q.page(mongo, Q.and(c), pageable,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("idMovimiento")), MovimientoFinanciero.class);
    }
}
