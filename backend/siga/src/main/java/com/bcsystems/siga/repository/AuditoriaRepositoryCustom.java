package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Auditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditoriaRepositoryCustom {

    Page<Auditoria> buscarConFiltros(String entidad, String usuario, Pageable pageable);

    List<Auditoria> buscarPorFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
