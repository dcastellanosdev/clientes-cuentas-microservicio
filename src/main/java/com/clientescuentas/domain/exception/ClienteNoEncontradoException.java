package com.clientescuentas.domain.exception;

public final class ClienteNoEncontradoException extends DominioException {

    private final String dni;

    public ClienteNoEncontradoException(String dni) {
        super("No se encontró ningún cliente con DNI: " + dni);
        this.dni = dni;
    }

    public String getDni() {
        return dni;
    }
}
