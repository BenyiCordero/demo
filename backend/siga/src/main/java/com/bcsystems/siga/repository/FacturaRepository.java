package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Factura;
import com.bcsystems.siga.domain.en.EstadoFactura;
import com.bcsystems.siga.repository.support.SigaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacturaRepository extends SigaRepository<Factura>, FacturaRepositoryCustom {

    List<Factura> findByVentaIdVentaOrderByFechaDesc(Integer idVenta);

    Optional<Factura> findFirstByVentaIdVentaAndEstado(Integer idVenta, EstadoFactura estado);

    boolean existsByVentaIdVentaAndEstado(Integer idVenta, EstadoFactura estado);
}
