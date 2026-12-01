package com.bcsystems.siga.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.Query;
import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Persona;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonaRepository extends SigaRepository<Persona>, PersonaRepositoryCustom {
    Optional<Persona> findByUsuarioIgnoreCase(String usuario);
    Optional<Persona> findByUsuario(String usuario);
    boolean existsByUsuarioIgnoreCase(String usuario);
    boolean existsByUsuarioIgnoreCaseAndIdPersonaNot(String usuario, Integer idPersona);

    Page<Persona> findByActiva(Boolean activa, Pageable pageable);

    @Query("{ 'rol' : null }")
    List<Persona> findPendientesMigracionRol();
}
