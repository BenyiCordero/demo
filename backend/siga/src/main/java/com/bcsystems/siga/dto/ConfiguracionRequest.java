package com.bcsystems.siga.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfiguracionRequest(
        @NotBlank String clave,
        @NotNull String valor,
        String descripcion
) {}