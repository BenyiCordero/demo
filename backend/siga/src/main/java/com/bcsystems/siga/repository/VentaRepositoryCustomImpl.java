package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Venta;
import com.bcsystems.siga.domain.en.EstadoVenta;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class VentaRepositoryCustomImpl implements VentaRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Venta> listarConFiltros(Integer idSucursal, Integer idCaja, EstadoVenta estado,
                                        LocalDateTime fechaInicio, LocalDateTime fechaFin, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        Q.eq(c, "cajaSucursalIdSucursal", idSucursal);
        Q.eq(c, "cajaIdCaja", idCaja);
        Q.eq(c, "estado", estado);
        Q.gte(c, "fecha", fechaInicio);
        Q.lte(c, "fecha", fechaFin);
        return Q.page(mongo, Q.and(c), pageable, Sort.by(Sort.Direction.DESC, "fecha"), Venta.class);
    }
}
