package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Persona;
import com.bcsystems.siga.domain.Rol;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class PersonaRepositoryCustomImpl implements PersonaRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Persona> buscar(Boolean activa, String texto, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "activa", activa);
        if (Q.has(texto)) {
            // también busca por nombre de rol: se resuelven primero los roles que coinciden
            List<Integer> rolIds = mongo.findDistinct(
                    Query.query(Criteria.where("nombre").regex(Q.contains(texto))), "idRol", Rol.class, Integer.class);
            Criteria porTexto = new Criteria().orOperator(
                    Criteria.where("nombre").regex(Q.contains(texto)),
                    Criteria.where("apellido").regex(Q.contains(texto)),
                    Criteria.where("usuario").regex(Q.contains(texto)),
                    Criteria.where("rolIdRol").in(rolIds));
            c.add(porTexto);
        }
        return Q.page(mongo, Q.and(c), pageable, Sort.by("idPersona"), Persona.class);
    }
}
