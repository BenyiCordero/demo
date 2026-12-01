package com.bcsystems.siga.mongo;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Campo desnormalizado: copia, al guardar, el valor de una ruta que pasa por referencias
 * ({@code @DBRef}), p. ej. {@code @RefValue("caja.sucursal.idSucursal") Integer cajaSucursalIdSucursal}.
 * <p>
 * Existe porque Spring Data MongoDB no puede filtrar a través de un {@code @DBRef}. Con el campo
 * guardado en el propio documento, los métodos derivados conservan su nombre
 * ({@code findByCajaSucursalIdSucursal(...)} resuelve a {@code cajaSucursalIdSucursal}) y usan índices.
 * <p>
 * Solo para datos que no cambian (ids, fechas de creación): no se refrescan si la referencia raíz
 * no se ha cargado.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface RefValue {

    /** Ruta de propiedades desde la entidad, separada por puntos. */
    String value();
}
