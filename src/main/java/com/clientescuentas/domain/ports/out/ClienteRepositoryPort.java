package com.clientescuentas.domain.ports.out;

import com.clientescuentas.domain.model.Cliente;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ClienteRepositoryPort {

    List<Cliente> buscarTodosConCuentas();

    List<Cliente> buscarMayoresDeEdadConCuentas(LocalDate fechaNacimientoMaxima);

    List<Cliente> buscarConSumaCuentasSuperiorA(Double cantidadMinima);

    Optional<Cliente> buscarPorDniConCuentas(String dni);

    boolean existePorDni(String dni);

    Cliente guardar(Cliente cliente);
}
