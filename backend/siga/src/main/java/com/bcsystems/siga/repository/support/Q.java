package com.bcsystems.siga.repository.support;

import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Utilidades para los filtros opcionales (equivalente a los {@code :param IS NULL OR ...} de JPQL). */
public final class Q {

    private Q() {
    }

    public static boolean has(String s) {
        return s != null && !s.isBlank();
    }

    /**
     * "Contiene", sin distinguir mayúsculas ni acentos (como la colación de MySQL): "lopez" encuentra "López".
     * El texto del usuario se escapa; nunca se interpreta como expresión regular.
     */
    public static Pattern contains(String s) {
        String base = java.text.Normalizer.normalize(s.trim(), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        StringBuilder rx = new StringBuilder();
        for (char c : base.toCharArray()) {
            switch (Character.toLowerCase(c)) {
                case 'a' -> rx.append("[aáàäâãÁÀÄÂÃ]");
                case 'e' -> rx.append("[eéèëêÉÈËÊ]");
                case 'i' -> rx.append("[iíìïîÍÌÏÎ]");
                case 'o' -> rx.append("[oóòöôõÓÒÖÔÕ]");
                case 'u' -> rx.append("[uúùüûÚÙÜÛ]");
                case 'n' -> rx.append("[nñNÑ]");
                default -> rx.append(Pattern.quote(String.valueOf(c)));
            }
        }
        return Pattern.compile(rx.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /** Añade {@code campo = valor} solo si valor no es null. */
    public static void eq(List<Criteria> out, String field, Object value) {
        if (value != null) out.add(Criteria.where(field).is(value));
    }

    public static void gte(List<Criteria> out, String field, Object value) {
        if (value != null) out.add(Criteria.where(field).gte(value));
    }

    public static void lte(List<Criteria> out, String field, Object value) {
        if (value != null) out.add(Criteria.where(field).lte(value));
    }

    /** Combina con AND; sin condiciones = todo. */
    public static Criteria and(List<Criteria> list) {
        return list.isEmpty() ? new Criteria() : new Criteria().andOperator(list.toArray(Criteria[]::new));
    }

    /** Criterio OR de "contiene" sobre varios campos. */
    public static Criteria anyContains(String text, String... fields) {
        Pattern p = contains(text);
        return new Criteria().orOperator(java.util.Arrays.stream(fields)
                .map(f -> Criteria.where(f).regex(p)).toArray(Criteria[]::new));
    }

    /** Página con orden por defecto; el orden del Pageable (si lo hay) tiene prioridad. */
    public static <T> Page<T> page(MongoTemplate t, Criteria c, Pageable pageable, Sort defaultSort, Class<T> type) {
        Query base = Query.query(c);
        Sort sort = pageable.isPaged() ? pageable.getSort().and(defaultSort) : defaultSort;
        Query paged = Query.query(c).with(pageable.isPaged()
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort) : pageable).with(sort);
        List<T> content = t.find(paged, type);
        return PageableExecutionUtils.getPage(content, pageable, () -> t.count(base, type));
    }

    /** Suma de un campo numérico (o expresión) con un filtro; 0 si no hay filas. */
    public static BigDecimal sum(MongoTemplate t, Class<?> type, Criteria c, Object fieldOrExpression) {
        var group = fieldOrExpression instanceof AggregationExpression e
                ? Aggregation.group().sum(e).as("total")
                : Aggregation.group().sum((String) fieldOrExpression).as("total");
        Document d = t.aggregate(Aggregation.newAggregation(type, Aggregation.match(c), group), Document.class)
                .getUniqueMappedResult();
        return d == null ? BigDecimal.ZERO : toBigDecimal(d.get("total"));
    }

    public static BigDecimal toBigDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof Decimal128 d) return d.bigDecimalValue();
        if (v instanceof BigDecimal b) return b;
        return new BigDecimal(v.toString());
    }

    public static <T> List<T> listOf(T... items) {
        return new ArrayList<>(List.of(items));
    }
}
