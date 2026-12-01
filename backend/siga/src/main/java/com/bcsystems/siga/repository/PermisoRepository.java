package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Permiso;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermisoRepository extends SigaRepository<Permiso>, PermisoRepositoryCustom {

    Optional<Permiso> findByClave(String clave);

    boolean existsByClave(String clave);

    List<Permiso> findAllByOrderByModuloAscClaveAsc();
}
