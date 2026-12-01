package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClienteRepository extends SigaRepository<Cliente>, ClienteRepositoryCustom {

    Page<Cliente> findByActivoTrueOrderByNombre(Pageable pageable);

    default Page<Cliente> findActivos(Pageable pageable) {
        return findByActivoTrueOrderByNombre(pageable);
    }

    Page<Cliente> findByTieneCreditoTrueAndActivoTrueOrderByNombre(Pageable pageable);

    default Page<Cliente> findCreditClients(Pageable pageable) {
        return findByTieneCreditoTrueAndActivoTrueOrderByNombre(pageable);
    }

    List<Cliente> findByEnListaNegraTrueAndActivoTrueOrderByFechaListaNegraDesc();

    /** Mismo nombre que antes; la consulta original también exigía activo = true. */
    default List<Cliente> findByEnListaNegraTrueOrderByFechaListaNegraDesc() {
        return findByEnListaNegraTrueAndActivoTrueOrderByFechaListaNegraDesc();
    }
}
