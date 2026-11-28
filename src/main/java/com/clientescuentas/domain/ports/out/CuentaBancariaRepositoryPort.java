package com.clientescuentas.domain.ports.out;

import com.clientescuentas.domain.model.CuentaBancaria;

import java.util.Optional;

public interface CuentaBancariaRepositoryPort {

    Optional<CuentaBancaria> buscarPorId(Long idCuenta);

    CuentaBancaria guardar(CuentaBancaria cuentaBancaria);
}
