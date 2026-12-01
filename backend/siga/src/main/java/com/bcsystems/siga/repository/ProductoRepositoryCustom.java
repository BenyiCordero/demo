package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Producto;
import com.bcsystems.siga.dto.ProductoVentaProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductoRepositoryCustom {

    BigDecimal sumStockActual();

    BigDecimal sumStockMinimo();

    /** Suma de costoPromedio * stockActual de los productos activos. */
    Double sumCostoTotalInventario();

    Page<Producto> buscarConFiltros(String search, Boolean activo, Integer idSucursal, Integer idCategoria, Pageable pageable);

    /** Productos activos para el punto de venta. */
    Page<ProductoVentaProjection> buscarParaVentaProyectado(String search, Integer idSucursal, Integer idCategoria, Pageable pageable);
}
