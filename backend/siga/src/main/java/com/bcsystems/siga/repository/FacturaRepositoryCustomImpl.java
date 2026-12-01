package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Factura;
import com.bcsystems.siga.domain.en.EstadoFactura;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class FacturaRepositoryCustomImpl implements FacturaRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Factura> buscar(String texto, EstadoFactura estado, Integer idCliente,
                                LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        List<Criteria> c = filtros(estado, inicio, fin);
        Q.eq(c, "clienteIdCliente", idCliente);
        if (Q.has(texto)) c.add(Q.anyContains(texto, "folioTexto", "receptorNombre", "receptorRfc"));
        return Q.page(mongo, Q.and(c), pageable, Sort.by(Sort.Direction.DESC, "fecha"), Factura.class);
    }

    @Override
    public long contar(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin) {
        return mongo.count(Query.query(Q.and(filtros(estado, inicio, fin))), Factura.class);
    }

    @Override
    public BigDecimal sumarTotal(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin) {
        return Q.sum(mongo, Factura.class, Q.and(filtros(estado, inicio, fin)), "total");
    }

    @Override
    public BigDecimal sumarIva(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin) {
        return Q.sum(mongo, Factura.class, Q.and(filtros(estado, inicio, fin)), "iva");
    }

    private List<Criteria> filtros(EstadoFactura estado, LocalDateTime inicio, LocalDateTime fin) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "estado", estado);
        Q.gte(c, "fecha", inicio);
        Q.lte(c, "fecha", fin);
        return c;
    }
}
