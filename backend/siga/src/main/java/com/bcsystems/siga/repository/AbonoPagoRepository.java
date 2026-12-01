package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.AbonoPago;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AbonoPagoRepository extends SigaRepository<AbonoPago> {
    List<AbonoPago> findByAbonoIdAbono(Integer idAbono);

    default List<AbonoPago> findByCajaAndFechaRange(Integer idCaja, LocalDateTime inicio, LocalDateTime fin) {
        return findByAbonoCajaIdCajaAndAbonoFechaBetween(idCaja, inicio, fin);
    }

    List<AbonoPago> findByAbonoCajaIdCajaAndAbonoFechaBetween(Integer idCaja, LocalDateTime inicio, LocalDateTime fin);
}
