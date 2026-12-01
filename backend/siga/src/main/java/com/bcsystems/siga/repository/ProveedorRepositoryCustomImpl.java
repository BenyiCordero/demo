package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Proveedor;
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
public class ProveedorRepositoryCustomImpl implements ProveedorRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Proveedor> buscarConFiltros(String search, Boolean activo, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        if (Q.has(search)) c.add(Q.anyContains(search, "nombre", "rfc"));
        Q.eq(c, "activo", activo);
        return Q.page(mongo, Q.and(c), pageable, Sort.by("nombre"), Proveedor.class);
    }
}
