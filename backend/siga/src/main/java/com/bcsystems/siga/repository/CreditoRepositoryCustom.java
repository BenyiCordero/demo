package com.bcsystems.siga.repository;

public interface CreditoRepositoryCustom {

    /** Suma del saldo pendiente de créditos ACTIVO o VENCIDO con saldo > 0. */
    Double sumarSaldoPendiente();
}
