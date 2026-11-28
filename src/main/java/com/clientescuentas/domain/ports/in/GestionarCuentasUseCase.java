package com.clientescuentas.domain.ports.in;

import com.clientescuentas.domain.model.CuentaBancaria;

public interface GestionarCuentasUseCase {

    CuentaBancaria crearCuenta(CrearCuentaCommand comando);

    CuentaBancaria actualizarTotal(Long idCuenta, Double nuevoTotal);
}
