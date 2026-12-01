package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CategoriaRepository extends SigaRepository<Categoria>, CategoriaRepositoryCustom {

    boolean existsByNombreIgnoreCase(String nombre);

    Page<Categoria> findByActivo(Boolean activo, Pageable pageable);

    List<Categoria> findByActivoTrueOrderByNombreAsc();

    default List<Categoria> findAllActivas() {
        return findByActivoTrueOrderByNombreAsc();
    }
}
