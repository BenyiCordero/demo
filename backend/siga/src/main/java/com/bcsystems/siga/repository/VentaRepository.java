package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Venta;
import com.bcsystems.siga.domain.en.EstadoVenta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends SigaRepository<Venta>, VentaRepositoryCustom {
    boolean existsByFolioPagare(String folioPagare);
    List<Venta> findByCajaIdCajaAndEstadoOrderByFechaDesc(Integer idCaja, EstadoVenta estado);
    List<Venta> findByCajaIdCajaAndEstadoInOrderByFechaDesc(Integer idCaja, List<EstadoVenta> estados);
    List<Venta> findByCajaIdCajaAndEstadoAndFechaBetweenOrderByFechaDesc(
            Integer idCaja, EstadoVenta estado, LocalDateTime inicio, LocalDateTime fin);
    List<Venta> findByCajaIdCajaAndFechaBetweenOrderByFechaDesc(
            Integer idCaja, LocalDateTime inicio, LocalDateTime fin);

    List<Venta> findByCajaSucursalIdSucursalAndEstadoOrderByFechaDesc(
            Integer idSucursal, EstadoVenta estado);
    List<Venta> findByCajaSucursalIdSucursalAndEstadoInOrderByFechaDesc(
            Integer idSucursal, List<EstadoVenta> estados);
}
