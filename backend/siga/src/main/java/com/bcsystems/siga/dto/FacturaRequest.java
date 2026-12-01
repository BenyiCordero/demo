package com.bcsystems.siga.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para emitir una factura a partir de una venta.
 * Los datos del receptor son opcionales: si faltan se toman del cliente de la venta
 * y, si la venta no tiene cliente, se factura a "Público en general".
 */
public record FacturaRequest(
        @NotNull(message = "La venta es obligatoria") Integer idVenta,
        @Size(max = 200) String receptorNombre,
        @Size(max = 13) String receptorRfc,
        @Size(max = 10) String receptorRegimen,
        @Size(max = 5) String receptorCp,
        @Size(max = 300) String nota
) {}
