package com.bcsystems.siga.dto;

import java.time.LocalDateTime;
import java.util.List;

public record FacturaResponse(
        Integer idFactura,
        String serie,
        Integer folio,
        String folioTexto,
        Integer idVenta,
        Integer idCliente,
        String usuario,
        LocalDateTime fecha,
        String emisorNombre,
        String emisorRfc,
        String emisorRegimen,
        String emisorCp,
        String receptorNombre,
        String receptorRfc,
        String receptorRegimen,
        String receptorCp,
        String receptorDomicilio,
        List<FacturaConceptoResponse> conceptos,
        Double subtotal,
        Double descuento,
        Double tasaIva,
        Double iva,
        Double total,
        String metodoPago,
        String formaPago,
        String nota,
        String estado,
        String motivoCancelacion,
        LocalDateTime fechaCancelacion,
        String canceladaPor
) {}
