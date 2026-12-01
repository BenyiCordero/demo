package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Credito;
import com.bcsystems.siga.domain.en.EstadoCredito;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.List;

@RequiredArgsConstructor
public class CreditoRepositoryCustomImpl implements CreditoRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Double sumarSaldoPendiente() {
        Criteria c = new Criteria().andOperator(
                Criteria.where("estado").in(List.of(EstadoCredito.ACTIVO, EstadoCredito.VENCIDO)),
                Criteria.where("saldoPendiente").gt(0));
        return Q.sum(mongo, Credito.class, c, "saldoPendiente").doubleValue();
    }
}
