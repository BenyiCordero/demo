package com.bcsystems.siga.dto;

public record FacturaStatsResponse(
        long emitidas,
        long canceladas,
        double totalEmitido,
        double ivaEmitido
) {}
