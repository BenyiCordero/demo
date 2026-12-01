package com.bcsystems.siga.mongo;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un campo {@code Integer} que se autoincrementa al guardar el documento por primera vez
 * (cuando es {@code null}). Convive con el {@code _id} (ObjectId) que genera Mongo.
 * <p>
 * La secuencia se llama como la colección, salvo que se indique {@link #sequence()}.
 * Ejemplo:
 * <pre>
 * &#64;Id private String id;
 * &#64;AutoIncrement &#64;Indexed(unique = true) private Integer idVenta;
 * </pre>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface AutoIncrement {

    /** Nombre de la secuencia; vacío = nombre de la colección. */
    String sequence() default "";
}
