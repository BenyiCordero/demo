package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Persona;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PersonaRepositoryCustom {

    Page<Persona> buscar(Boolean activa, String texto, Pageable pageable);
}
