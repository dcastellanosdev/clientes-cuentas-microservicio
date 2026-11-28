package com.clientescuentas.domain.model;

import java.time.LocalDate;
import java.util.List;

public record Cliente(
        String dni,
        String nombre,
        String apellido1,
        String apellido2,
        LocalDate fechaNacimiento,
        List<CuentaBancaria> cuentas
) {

    public static final int EDAD_MAYORIA = 18;

    public Cliente {
        if (dni == null || dni.isBlank()) {
            throw new IllegalArgumentException("El DNI del cliente es obligatorio");
        }
        cuentas = cuentas == null ? List.of() : List.copyOf(cuentas);
    }

    public static Cliente nuevoSoloConDni(String dni) {
        return new Cliente(dni, null, null, null, null, List.of());
    }

    public static LocalDate fechaLimiteMayoriaEdad(LocalDate fechaReferencia) {
        return fechaReferencia.minusYears(EDAD_MAYORIA);
    }

    public double saldoTotal() {
        return cuentas.stream()
                .mapToDouble(CuentaBancaria::total)
                .sum();
    }
}
