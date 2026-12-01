package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Permiso;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;

@RequiredArgsConstructor
public class PermisoRepositoryCustomImpl implements PermisoRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public List<String> findAllModulos() {
        return mongo.findDistinct(new Query(), "modulo", Permiso.class, String.class).stream().sorted().toList();
    }
}
