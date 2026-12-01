package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Cliente;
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
public class ClienteRepositoryCustomImpl implements ClienteRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Cliente> buscar(String search, Pageable pageable) {
        return buscarConActivo(search, null, pageable);
    }

    @Override
    public Page<Cliente> buscarConActivo(String search, Boolean activo, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "activo", activo);
        if (Q.has(search)) c.add(Q.anyContains(search, "nombre", "apellidoPaterno", "telefono"));
        return Q.page(mongo, Q.and(c), pageable, Sort.by("nombre"), Cliente.class);
    }
}
