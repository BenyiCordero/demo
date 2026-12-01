package com.bcsystems.siga.domain;

import lombok.*;

import java.math.BigDecimal;

/** Renglón de una factura. Se guarda incrustado en la factura (copia fija al emitir). Importes sin IVA. */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FacturaConcepto {

    private String sku;
    private String descripcion;
    private String unidad;
    private BigDecimal cantidad;
    /** Valor unitario antes de IVA. */
    private Double valorUnitario;
    /** Importe antes de IVA (cantidad x valor unitario). */
    private Double importe;
}
