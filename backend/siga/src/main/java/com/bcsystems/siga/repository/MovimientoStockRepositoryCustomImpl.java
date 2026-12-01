package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.MovimientoStock;
import com.bcsystems.siga.domain.en.TipoMovimiento;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class MovimientoStockRepositoryCustomImpl implements MovimientoStockRepositoryCustom {

    private static final Sort POR_FECHA_DESC = Sort.by(Sort.Direction.DESC, "fechaMovimiento");

    private final MongoTemplate mongo;

    @Override
    public Page<MovimientoStock> buscarConFiltros(Integer idProducto, Integer idSucursal, TipoMovimiento tipo,
                                                  LocalDateTime fechaInicio, LocalDateTime fechaFin, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "productoIdProducto", idProducto);
        Q.eq(c, "sucursalIdSucursal", idSucursal);
        Q.eq(c, "tipoMovimiento", tipo);
        Q.gte(c, "fechaMovimiento", fechaInicio);
        Q.lte(c, "fechaMovimiento", fechaFin);
        return Q.page(mongo, Q.and(c), pageable, POR_FECHA_DESC, MovimientoStock.class);
    }

    @Override
    public List<MovimientoStock> buscarMovimientosPorFechas(Integer idSucursal, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "sucursalIdSucursal", idSucursal);
        Q.gte(c, "fechaMovimiento", fechaInicio);
        Q.lte(c, "fechaMovimiento", fechaFin);
        return mongo.find(Query.query(Q.and(c)).with(POR_FECHA_DESC), MovimientoStock.class);
    }
}
