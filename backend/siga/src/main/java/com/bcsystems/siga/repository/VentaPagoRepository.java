package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.VentaPago;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaPagoRepository extends SigaRepository<VentaPago> {
    List<VentaPago> findByVentaIdVenta(Integer idVenta);

    List<VentaPago> findByVentaCajaIdCajaAndVentaFechaBetween(Integer idCaja, LocalDateTime inicio, LocalDateTime fin);

    default List<VentaPago> findByCajaAndFechaRange(Integer idCaja, LocalDateTime inicio, LocalDateTime fin) {
        return findByVentaCajaIdCajaAndVentaFechaBetween(idCaja, inicio, fin);
    }
}
