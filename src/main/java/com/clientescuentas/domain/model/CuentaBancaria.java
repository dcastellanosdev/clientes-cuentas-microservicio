package com.clientescuentas.domain.model;

import java.util.Objects;

public record CuentaBancaria(
        Long id,
        String dniCliente,
        TipoCuenta tipoCuenta,
        Double total
) {

    public CuentaBancaria {
        if (dniCliente == null || dniCliente.isBlank()) {
            throw new IllegalArgumentException("El DNI del cliente titular es obligatorio");
        }
        Objects.requireNonNull(tipoCuenta, "El tipo de cuenta es obligatorio");
        if (total == null || total < 0) {
            throw new IllegalArgumentException("El saldo total de la cuenta debe ser mayor o igual a 0");
        }
    }

    public static CuentaBancaria nueva(String dniCliente, TipoCuenta tipoCuenta, Double total) {
        return new CuentaBancaria(null, dniCliente, tipoCuenta, total);
    }

    public CuentaBancaria conTotalActualizado(Double nuevoTotal) {
        return new CuentaBancaria(id, dniCliente, tipoCuenta, nuevoTotal);
    }
}
