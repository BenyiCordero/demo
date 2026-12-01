package com.bcsystems.siga.repository.support;

import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.repository.query.MongoEntityInformation;
import org.springframework.data.mongodb.repository.support.SimpleMongoRepository;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación de {@link SigaRepository}: resuelve el entero por el campo {@code @AutoIncrement} de la entidad. */
public class SigaMongoRepository<T> extends SimpleMongoRepository<T, String> implements SigaRepository<T> {

    private final MongoOperations mongo;
    private final Class<T> type;
    private final String intIdField;

    public SigaMongoRepository(MongoEntityInformation<T, String> entityInformation, MongoOperations mongo) {
        super(entityInformation, mongo);
        this.mongo = mongo;
        this.type = entityInformation.getJavaType();
        List<String> found = new ArrayList<>();
        ReflectionUtils.doWithFields(type, f -> found.add(f.getName()), f -> f.isAnnotationPresent(AutoIncrement.class));
        if (found.size() != 1) {
            throw new IllegalStateException(type.getName() + " debe tener exactamente un campo @AutoIncrement");
        }
        this.intIdField = found.get(0);
    }

    @Override
    public Optional<T> findById(Integer id) {
        return Optional.ofNullable(mongo.findOne(byInt(id), type));
    }

    @Override
    public boolean existsById(Integer id) {
        return mongo.exists(byInt(id), type);
    }

    @Override
    public void deleteById(Integer id) {
        mongo.remove(byInt(id), type);
    }

    @Override
    public List<T> findAllByIntegerIds(Iterable<Integer> ids) {
        List<Integer> list = new ArrayList<>();
        ids.forEach(list::add);
        return mongo.find(Query.query(Criteria.where(intIdField).in(list)), type);
    }

    private Query byInt(Integer id) {
        return Query.query(Criteria.where(intIdField).is(id));
    }
}
