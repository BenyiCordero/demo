package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Venta;
import com.bcsystems.siga.domain.VentaDetalle;
import com.bcsystems.siga.domain.en.EstadoVenta;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class VentaDetalleRepositoryCustomImpl implements VentaDetalleRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public BigDecimal sumCantidadEnEspera(Integer idProducto, Integer idSucursal) {
        // El estado de la venta cambia, por eso no se desnormaliza en el detalle: se consulta primero.
        List<Integer> ventasEnEspera = mongo.findDistinct(
                Query.query(new Criteria().andOperator(
                        Criteria.where("cajaSucursalIdSucursal").is(idSucursal),
                        Criteria.where("estado").is(EstadoVenta.ESPERA))),
                "idVenta", Venta.class, Integer.class);
        if (ventasEnEspera.isEmpty()) return BigDecimal.ZERO;
        Criteria c = new Criteria().andOperator(
                Criteria.where("productoIdProducto").is(idProducto),
                Criteria.where("ventaIdVenta").in(ventasEnEspera));
        return Q.sum(mongo, VentaDetalle.class, c, "cantidad");
    }
}
