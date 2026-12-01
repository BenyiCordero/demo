package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.InventarioSucursal;
import com.bcsystems.siga.domain.Sucursal;
import com.bcsystems.siga.dto.InventarioSucursalProjection;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class InventarioSucursalRepositoryCustomImpl implements InventarioSucursalRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public List<InventarioSucursalProjection> findProyeccionPorIds(Integer idSucursal, Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<Criteria> c = new ArrayList<>();
        c.add(Criteria.where("productoIdProducto").in(ids));
        Q.eq(c, "sucursalIdSucursal", idSucursal);
        List<InventarioSucursal> inventarios = mongo.find(Query.query(Q.and(c)), InventarioSucursal.class);

        List<Integer> sucursalIds = inventarios.stream().map(InventarioSucursal::getSucursalIdSucursal).distinct().toList();
        Map<Integer, String> nombres = mongo.find(Query.query(Criteria.where("idSucursal").in(sucursalIds)), Sucursal.class)
                .stream().collect(Collectors.toMap(Sucursal::getIdSucursal, Sucursal::getNombre, (a, b) -> a));

        return inventarios.stream().map(i -> new InventarioSucursalProjection(
                i.getIdInventarioSucursal(), i.getProductoIdProducto(), i.getSucursalIdSucursal(),
                nombres.get(i.getSucursalIdSucursal()), i.getStock(), i.getStockMinimo(), i.getStockMaximo())).toList();
    }

    @Override
    public List<Object[]> sumCostoPorSucursal() {
        // inner join con producto y sucursal; costoPromedio nulo cuenta como 0
        List<Document> pipeline = List.of(
                Document.parse("{ $lookup: { from: 'producto', localField: 'productoIdProducto', foreignField: 'idProducto', as: 'p' } }"),
                Document.parse("{ $unwind: '$p' }"),
                Document.parse("{ $lookup: { from: 'sucursal', localField: 'sucursalIdSucursal', foreignField: 'idSucursal', as: 's' } }"),
                Document.parse("{ $unwind: '$s' }"),
                Document.parse("{ $group: { _id: '$s.nombre', total: { $sum: { $multiply: [ { $ifNull: ['$p.costoPromedio', 0] }, { $ifNull: ['$stock', 0] } ] } } } }"));
        List<Object[]> out = new ArrayList<>();
        mongo.getCollection("inventario_sucursal").aggregate(pipeline)
                .forEach(d -> out.add(new Object[]{d.get("_id"), Q.toBigDecimal(d.get("total")).doubleValue()}));
        return out;
    }
}
