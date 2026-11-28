package com.clientescuentas.application.service;

import com.clientescuentas.domain.exception.ClienteNoEncontradoException;
import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.ports.in.ConsultarClientesUseCase;
import com.clientescuentas.domain.ports.out.ClienteRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarClientesService implements ConsultarClientesUseCase {

    private final ClienteRepositoryPort clienteRepositoryPort;
    private final Clock clock;

    @Autowired
    public ConsultarClientesService(ClienteRepositoryPort clienteRepositoryPort) {
        this(clienteRepositoryPort, Clock.systemDefaultZone());
    }

    // Permite inyectar un Clock fijo en tests unitarios para validar el cálculo de mayoría de edad sin acoplamiento al reloj del sistema
    public ConsultarClientesService(ClienteRepositoryPort clienteRepositoryPort, Clock clock) {
        this.clienteRepositoryPort = clienteRepositoryPort;
        this.clock = clock;
    }

    @Override
    public List<Cliente> obtenerTodos() {
        return clienteRepositoryPort.buscarTodosConCuentas();
    }

    @Override
    public List<Cliente> obtenerMayoresDeEdad() {
        LocalDate fechaNacimientoMaxima = Cliente.fechaLimiteMayoriaEdad(LocalDate.now(clock));
        return clienteRepositoryPort.buscarMayoresDeEdadConCuentas(fechaNacimientoMaxima);
    }

    @Override
    public List<Cliente> obtenerConCuentaSuperiorA(Double cantidad) {
        if (cantidad == null || cantidad < 0) {
            throw new IllegalArgumentException("La cantidad mínima debe ser mayor o igual a 0");
        }
        return clienteRepositoryPort.buscarConSumaCuentasSuperiorA(cantidad);
    }

    @Override
    public Cliente obtenerPorDni(String dni) {
        return clienteRepositoryPort.buscarPorDniConCuentas(dni)
                .orElseThrow(() -> new ClienteNoEncontradoException(dni));
    }
}
