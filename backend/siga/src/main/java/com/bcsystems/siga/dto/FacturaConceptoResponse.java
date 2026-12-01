package com.bcsystems.siga.dto;

public record FacturaConceptoResponse(
        String sku,
        String descripcion,
        String unidad,
        java.math.BigDecimal cantidad,
        Double valorUnitario,
        Double importe
) {}
