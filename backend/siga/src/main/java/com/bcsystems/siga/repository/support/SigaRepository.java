package com.bcsystems.siga.repository.support;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

/**
 * Base de todos los repositorios. El {@code _id} es un ObjectId ({@code String}), pero el sistema
 * trabaja con el entero autoincremental ({@code @AutoIncrement}); estas sobrecargas permiten seguir
 * llamando {@code findById(1)} igual que con JPA.
 */
@NoRepositoryBean
public interface SigaRepository<T> extends MongoRepository<T, String> {

    Optional<T> findById(Integer id);

    boolean existsById(Integer id);

    void deleteById(Integer id);

    /** Equivale al antiguo {@code findAllById(Iterable<Integer>)} (mismo borrado de tipos que la versión String). */
    List<T> findAllByIntegerIds(Iterable<Integer> ids);
}
