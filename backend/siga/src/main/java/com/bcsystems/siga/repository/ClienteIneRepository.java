package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.ClienteIne;

import java.util.Optional;

public interface ClienteIneRepository extends SigaRepository<ClienteIne> {
    Optional<ClienteIne> findByClienteIdCliente(Integer idCliente);
}
