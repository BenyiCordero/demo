package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoriaRepositoryCustom {

    Page<Categoria> buscar(String search, Pageable pageable);
}
