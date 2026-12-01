package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Credito;
import com.bcsystems.siga.domain.en.EstadoCredito;

import java.util.List;
import java.util.Optional;

public interface CreditoRepository extends SigaRepository<Credito>, CreditoRepositoryCustom {

    Optional<Credito> findByVentaIdVenta(Integer idVenta);

    List<Credito> findByClienteIdClienteAndEstadoOrderByFechaCreacionDesc(Integer idCliente, EstadoCredito estado);

    boolean existsByFolio(String folio);

    List<Credito> findByClienteIdClienteOrderByFechaCreacionDesc(Integer idCliente);

    default List<Credito> findActivosByCliente(Integer idCliente) {
        return findByClienteIdClienteOrderByFechaCreacionDesc(idCliente);
    }
}
