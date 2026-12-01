package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.ReservaProducto;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaProductoRepository extends SigaRepository<ReservaProducto> {

    List<ReservaProducto> findByCajaIdCaja(Integer idCaja);

    List<ReservaProducto> findByCajaSucursalIdSucursal(Integer idSucursal);

    List<ReservaProducto> findByExpiraEnBefore(LocalDateTime fecha);

    void deleteByCajaIdCaja(Integer idCaja);

    Optional<ReservaProducto> findByCajaIdCajaAndIdProducto(Integer idCaja, Integer idProducto);

    List<ReservaProducto> findByIdProductoAndCajaSucursalIdSucursalAndExpiraEnAfter(
            Integer idProducto, Integer idSucursal, LocalDateTime now);

    default java.math.BigDecimal sumCantidadReservada(Integer idProducto, Integer idSucursal, LocalDateTime now) {
        return findByIdProductoAndCajaSucursalIdSucursalAndExpiraEnAfter(idProducto, idSucursal, now).stream()
                .map(ReservaProducto::getCantidad)
                .filter(java.util.Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
}
