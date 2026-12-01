package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.ProductoMultimedia;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductoMultimediaRepository extends SigaRepository<ProductoMultimedia> {
    List<ProductoMultimedia> findByProductoIdProductoOrderByOrdenAscIdMultimediaAsc(Integer idProducto);
    List<ProductoMultimedia> findByProductoIdProductoInOrderByOrdenAscIdMultimediaAsc(Collection<Integer> ids);
    List<ProductoMultimedia> findByProductoIdProductoInAndTipoOrderByEsPrincipalDescOrdenAscIdMultimediaAsc(Collection<Integer> ids, String tipo);
    long countByProductoIdProducto(Integer idProducto);
    Optional<ProductoMultimedia> findFirstByProductoIdProductoAndEsPrincipalTrueAndTipoOrderByOrdenAsc(Integer idProducto, String tipo);

    Optional<ProductoMultimedia> findFirstByProductoIdProductoOrderByOrdenDesc(Integer idProducto);

    default int maxOrden(Integer idProducto) {
        return findFirstByProductoIdProductoOrderByOrdenDesc(idProducto)
                .map(ProductoMultimedia::getOrden)
                .filter(java.util.Objects::nonNull)
                .orElse(-1);
    }
}
