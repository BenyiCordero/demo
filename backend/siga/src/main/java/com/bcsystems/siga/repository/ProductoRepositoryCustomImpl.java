package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.InventarioSucursal;
import com.bcsystems.siga.domain.Producto;
import com.bcsystems.siga.dto.ProductoVentaProjection;
import com.bcsystems.siga.repository.support.Q;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class ProductoRepositoryCustomImpl implements ProductoRepositoryCustom {

    private static final Sort POR_ID = Sort.by("idProducto");

    private final MongoTemplate mongo;

    @Override
    public BigDecimal sumStockActual() {
        return Q.sum(mongo, Producto.class, new Criteria(), "stockActual");
    }

    @Override
    public BigDecimal sumStockMinimo() {
        return Q.sum(mongo, Producto.class, new Criteria(), "stockMinimo");
    }

    @Override
    public Double sumCostoTotalInventario() {
        var costoPorStock = ArithmeticOperators.Multiply
                .valueOf(ConditionalOperators.ifNull("costoPromedio").then(0)).multiplyBy("stockActual");
        return Q.sum(mongo, Producto.class, Criteria.where("activo").is(true), costoPorStock).doubleValue();
    }

    @Override
    public Page<Producto> buscarConFiltros(String search, Boolean activo, Integer idSucursal, Integer idCategoria, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        filtrosComunes(c, search, idSucursal, idCategoria);
        Q.eq(c, "activo", activo);
        return Q.page(mongo, Q.and(c), pageable, POR_ID, Producto.class);
    }

    @Override
    public Page<ProductoVentaProjection> buscarParaVentaProyectado(String search, Integer idSucursal, Integer idCategoria, Pageable pageable) {
        List<Criteria> c = new ArrayList<>();
        filtrosComunes(c, search, idSucursal, idCategoria);
        c.add(Criteria.where("activo").is(true));
        return Q.page(mongo, Q.and(c), pageable, POR_ID, Producto.class).map(p -> new ProductoVentaProjection(
                p.getIdProducto(), p.getSku(), p.getNombre(), p.getPrecioBase(), p.getStockActual(),
                p.getCostoPromedio(), p.getActivo(), p.getUnidadMedida()));
    }

    private void filtrosComunes(List<Criteria> c, String search, Integer idSucursal, Integer idCategoria) {
        if (Q.has(search)) c.add(Q.anyContains(search, "nombre", "sku"));
        if (idSucursal != null) {
            // equivale al EXISTS sobre inventario_sucursal
            List<Integer> enSucursal = mongo.findDistinct(
                    Query.query(Criteria.where("sucursalIdSucursal").is(idSucursal)),
                    "productoIdProducto", InventarioSucursal.class, Integer.class);
            c.add(Criteria.where("idProducto").in(enSucursal));
        }
        Q.eq(c, "categoriaIdCategoria", idCategoria);
    }
}
