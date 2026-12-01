package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Promocion;
import com.bcsystems.siga.domain.en.TipoPromocion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PromocionRepositoryCustom {

    Page<Promocion> listarConFiltros(TipoPromocion tipo, Boolean activo, Pageable pageable);
}
