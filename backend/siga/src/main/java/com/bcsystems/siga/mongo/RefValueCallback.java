package com.bcsystems.siga.mongo;

import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.mongodb.core.convert.LazyLoadingProxy;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Antes de guardar, rellena los campos {@link RefValue} navegando la ruta por los getters
 * (así se resuelven los proxies lazy de {@code @DBRef}).
 * <p>
 * En una entidad ya persistida, si la primera referencia de la ruta sigue siendo un proxy lazy
 * se asume que no ha cambiado desde que se leyó el documento: se conserva el valor guardado y no
 * se hace ninguna consulta extra. (Limitación: reasignar a una entidad persistida un proxy ajeno
 * no refresca el valor; asignar una entidad cargada, lo normal, sí.) En entidades nuevas se calcula siempre.
 */
@Component
public class RefValueCallback implements BeforeConvertCallback<Object> {

    private final ClassValue<List<Field>> fieldsByClass = new ClassValue<>() {
        @Override
        protected List<Field> computeValue(Class<?> type) {
            List<Field> found = new ArrayList<>();
            ReflectionUtils.doWithFields(type, f -> {
                ReflectionUtils.makeAccessible(f);
                found.add(f);
            }, f -> f.isAnnotationPresent(RefValue.class));
            return List.copyOf(found);
        }
    };

    @Override
    public Object onBeforeConvert(Object entity, String collection) {
        List<Field> fields = fieldsByClass.get(entity.getClass());
        if (fields.isEmpty()) return entity;
        boolean isNew = new BeanWrapperImpl(entity).getPropertyValue("id") == null;
        for (Field field : fields) {
            String[] path = field.getAnnotation(RefValue.class).value().split("\\.");
            Object current = new BeanWrapperImpl(entity).getPropertyValue(path[0]);
            if (!isNew && current instanceof LazyLoadingProxy) {
                continue; // referencia intacta: se conserva el valor persistido
            }
            for (int i = 1; i < path.length && current != null; i++) {
                current = new BeanWrapperImpl(current).getPropertyValue(path[i]);
            }
            ReflectionUtils.setField(field, entity, current);
        }
        return entity;
    }
}
