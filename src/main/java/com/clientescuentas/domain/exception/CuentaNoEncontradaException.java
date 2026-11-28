package com.clientescuentas.domain.exception;

public final class CuentaNoEncontradaException extends DominioException {

    private final Long idCuenta;

    public CuentaNoEncontradaException(Long idCuenta) {
        super("No se encontró ninguna cuenta bancaria con ID: " + idCuenta);
        this.idCuenta = idCuenta;
    }

    public Long getIdCuenta() {
        return idCuenta;
    }
}
