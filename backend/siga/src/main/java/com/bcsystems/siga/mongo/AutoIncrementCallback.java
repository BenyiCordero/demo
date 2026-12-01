package com.bcsystems.siga.mongo;

import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Antes de convertir/guardar cualquier documento, asigna el siguiente valor de secuencia
 * a los campos {@link AutoIncrement} que estén en {@code null}. Los servicios siguen
 * haciendo {@code repository.save(x)} como con JPA.
 */
@Component
public class AutoIncrementCallback implements BeforeConvertCallback<Object> {

    private final SequenceGeneratorService sequences;

    private final ClassValue<List<Field>> fieldsByClass = new ClassValue<>() {
        @Override
        protected List<Field> computeValue(Class<?> type) {
            List<Field> found = new ArrayList<>();
            ReflectionUtils.doWithFields(type, f -> {
                if (!Integer.class.equals(f.getType())) {
                    throw new IllegalStateException(
                            "@AutoIncrement requiere Integer: " + type.getName() + "." + f.getName());
                }
                ReflectionUtils.makeAccessible(f);
                found.add(f);
            }, f -> f.isAnnotationPresent(AutoIncrement.class));
            return List.copyOf(found);
        }
    };

    public AutoIncrementCallback(SequenceGeneratorService sequences) {
        this.sequences = sequences;
    }

    @Override
    public Object onBeforeConvert(Object entity, String collection) {
        for (Field field : fieldsByClass.get(entity.getClass())) {
            if (ReflectionUtils.getField(field, entity) == null) {
                String custom = field.getAnnotation(AutoIncrement.class).sequence();
                ReflectionUtils.setField(field, entity, sequences.next(custom.isEmpty() ? collection : custom));
            }
        }
        return entity;
    }
}
