package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Proveedor;
import com.bcsystems.siga.domain.Recepcion;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class RecepcionRepositoryCustomImpl implements RecepcionRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public List<Recepcion> buscar(String search, Integer idSucursal) {
        List<Criteria> c = new ArrayList<>();
        if (Q.has(search)) {
            List<Integer> proveedorIds = mongo.findDistinct(
                    Query.query(Criteria.where("nombre").regex(Q.contains(search))), "idProveedor", Proveedor.class, Integer.class);
            c.add(new Criteria().orOperator(
                    Criteria.where("folio").regex(Q.contains(search)),
                    Criteria.where("proveedorIdProveedor").in(proveedorIds)));
        }
        Q.eq(c, "sucursalIdSucursal", idSucursal);
        return mongo.find(Query.query(Q.and(c)).with(Sort.by(Sort.Direction.DESC, "fechaRecepcion")), Recepcion.class);
    }

    @Override
    public BigDecimal sumTotalMetros() {
        return Q.sum(mongo, Recepcion.class, new Criteria(), "totalMetros");
    }
}
