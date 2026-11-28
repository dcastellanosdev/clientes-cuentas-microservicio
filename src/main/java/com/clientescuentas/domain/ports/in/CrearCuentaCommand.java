package com.clientescuentas.domain.ports.in;

import com.clientescuentas.domain.model.TipoCuenta;

import java.util.Objects;

public record CrearCuentaCommand(
        String dniCliente,
        TipoCuenta tipoCuenta,
        Double total
) {

    public CrearCuentaCommand {
        if (dniCliente == null || dniCliente.isBlank()) {
            throw new IllegalArgumentException("El DNI del cliente es obligatorio");
        }
        Objects.requireNonNull(tipoCuenta, "El tipo de cuenta es obligatorio");
        if (total == null || total < 0) {
            throw new IllegalArgumentException("El saldo inicial debe ser mayor o igual a 0");
        }
    }
}
