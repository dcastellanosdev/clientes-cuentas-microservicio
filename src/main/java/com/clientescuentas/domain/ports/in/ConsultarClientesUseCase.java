package com.clientescuentas.domain.ports.in;

import com.clientescuentas.domain.model.Cliente;

import java.util.List;

public interface ConsultarClientesUseCase {

    List<Cliente> obtenerTodos();

    List<Cliente> obtenerMayoresDeEdad();

    List<Cliente> obtenerConCuentaSuperiorA(Double cantidad);

    Cliente obtenerPorDni(String dni);
}
