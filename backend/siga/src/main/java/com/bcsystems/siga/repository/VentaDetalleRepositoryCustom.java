package com.bcsystems.siga.repository;

import java.math.BigDecimal;

public interface VentaDetalleRepositoryCustom {

    /** Cantidad de un producto en ventas en ESPERA de una sucursal. */
    BigDecimal sumCantidadEnEspera(Integer idProducto, Integer idSucursal);
}
