package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.CarritoItemRapido;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarritoItemRapidoRepository extends SigaRepository<CarritoItemRapido> {

    List<CarritoItemRapido> findByCajaIdCaja(Integer idCaja);

    void deleteByCajaIdCaja(Integer idCaja);

    /** Antes era una consulta nativa; se conserva el nombre para no tocar los servicios. */
    default void deleteByCajaIdCajaNative(Integer idCaja) {
        deleteByCajaIdCaja(idCaja);
    }
}
