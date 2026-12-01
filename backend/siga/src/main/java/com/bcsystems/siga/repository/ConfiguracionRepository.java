package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Configuracion;

import java.util.Optional;

public interface ConfiguracionRepository extends SigaRepository<Configuracion> {
    Optional<Configuracion> findByClave(String clave);
}
