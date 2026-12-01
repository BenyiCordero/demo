package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClienteRepositoryCustom {

    Page<Cliente> buscar(String search, Pageable pageable);

    Page<Cliente> buscarConActivo(String search, Boolean activo, Pageable pageable);
}
