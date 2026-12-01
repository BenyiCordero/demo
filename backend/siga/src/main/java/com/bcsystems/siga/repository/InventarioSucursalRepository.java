package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.InventarioSucursal;
import com.bcsystems.siga.dto.InventarioSucursalProjection;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventarioSucursalRepository extends SigaRepository<InventarioSucursal>, InventarioSucursalRepositoryCustom {
    List<InventarioSucursal> findByProductoIdProducto(Integer idProducto);
    Optional<InventarioSucursal> findByProductoIdProductoAndSucursalIdSucursal(Integer idProducto, Integer idSucursal);

    void deleteByProductoIdProducto(Integer idProducto);
}
