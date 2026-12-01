package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Categoria;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;

@RequiredArgsConstructor
public class CategoriaRepositoryCustomImpl implements CategoriaRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Categoria> buscar(String search, Pageable pageable) {
        Criteria c = Q.has(search) ? Criteria.where("nombre").regex(Q.contains(search)) : new Criteria();
        return Q.page(mongo, c, pageable, Sort.by("nombre"), Categoria.class);
    }
}
