package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.PermisoAdicional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PermisoAdicionalRepository extends SigaRepository<PermisoAdicional> {

    List<PermisoAdicional> findByPersonaIdPersona(Integer idPersona);

    void deleteByPersonaIdPersona(Integer idPersona);
}
