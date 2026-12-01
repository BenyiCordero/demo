package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Proveedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProveedorRepositoryCustom {

    Page<Proveedor> buscarConFiltros(String search, Boolean activo, Pageable pageable);
}
