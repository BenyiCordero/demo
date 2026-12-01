package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Auditoria;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class AuditoriaRepositoryCustomImpl implements AuditoriaRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Auditoria> buscarConFiltros(String entidad, String usuario, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "entidad", entidad);
        if (Q.has(usuario)) c.add(Criteria.where("usuario").regex(Q.contains(usuario)));
        return Q.page(mongo, Q.and(c), pageable, Sort.by(Sort.Direction.DESC, "fecha"), Auditoria.class);
    }

    @Override
    public List<Auditoria> buscarPorFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<Criteria> c = new ArrayList<>();
        Q.gte(c, "fecha", fechaInicio);
        Q.lte(c, "fecha", fechaFin);
        return mongo.find(Query.query(Q.and(c)).with(Sort.by(Sort.Direction.DESC, "fecha")), Auditoria.class);
    }
}
