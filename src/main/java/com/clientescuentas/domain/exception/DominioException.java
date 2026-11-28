package com.clientescuentas.domain.exception;

public sealed abstract class DominioException extends RuntimeException
        permits ClienteNoEncontradoException, CuentaNoEncontradaException {

    protected DominioException(String mensaje) {
        super(mensaje);
    }
}
