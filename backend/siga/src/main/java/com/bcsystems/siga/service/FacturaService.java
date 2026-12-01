package com.bcsystems.siga.service;

import com.bcsystems.siga.dto.FacturaRequest;
import com.bcsystems.siga.dto.FacturaResponse;
import com.bcsystems.siga.dto.FacturaStatsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface FacturaService {

    FacturaResponse crear(FacturaRequest request);

    FacturaResponse obtener(Integer idFactura);

    List<FacturaResponse> listarPorVenta(Integer idVenta);

    Page<FacturaResponse> listar(String texto, String estado, Integer idCliente,
                                 LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    FacturaResponse cancelar(Integer idFactura, String motivo);

    FacturaStatsResponse stats(LocalDateTime inicio, LocalDateTime fin);
}
