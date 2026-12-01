package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.PrecioCliente;

import java.util.List;
import java.util.Optional;

public interface PrecioClienteRepository extends SigaRepository<PrecioCliente> {
    List<PrecioCliente> findByClienteIdCliente(Integer idCliente);

    Optional<PrecioCliente> findByClienteIdClienteAndProductoIdProducto(Integer idCliente, Integer idProducto);

    List<PrecioCliente> findByProductoIdProducto(Integer idProducto);

    long countByClienteIdCliente(Integer idCliente);

    void deleteByClienteIdCliente(Integer idCliente);
}
