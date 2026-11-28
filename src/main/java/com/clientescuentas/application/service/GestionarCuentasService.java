package com.clientescuentas.application.service;

import com.clientescuentas.domain.exception.CuentaNoEncontradaException;
import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.domain.ports.in.CrearCuentaCommand;
import com.clientescuentas.domain.ports.in.GestionarCuentasUseCase;
import com.clientescuentas.domain.ports.out.ClienteRepositoryPort;
import com.clientescuentas.domain.ports.out.CuentaBancariaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GestionarCuentasService implements GestionarCuentasUseCase {

    private final ClienteRepositoryPort clienteRepositoryPort;
    private final CuentaBancariaRepositoryPort cuentaBancariaRepositoryPort;

    public GestionarCuentasService(
            ClienteRepositoryPort clienteRepositoryPort,
            CuentaBancariaRepositoryPort cuentaBancariaRepositoryPort
    ) {
        this.clienteRepositoryPort = clienteRepositoryPort;
        this.cuentaBancariaRepositoryPort = cuentaBancariaRepositoryPort;
    }

    @Override
    public CuentaBancaria crearCuenta(CrearCuentaCommand comando) {
        String dni = comando.dniCliente().trim();
        // Comprobación ligera por existencia para evitar cargar cuentas previas en memoria antes del alta
        if (!clienteRepositoryPort.existePorDni(dni)) {
            clienteRepositoryPort.guardar(Cliente.nuevoSoloConDni(dni));
        }
        CuentaBancaria nuevaCuenta = CuentaBancaria.nueva(dni, comando.tipoCuenta(), comando.total());
        return cuentaBancariaRepositoryPort.guardar(nuevaCuenta);
    }

    @Override
    public CuentaBancaria actualizarTotal(Long idCuenta, Double nuevoTotal) {
        return cuentaBancariaRepositoryPort.buscarPorId(idCuenta)
                .map(cuenta -> cuenta.conTotalActualizado(nuevoTotal))
                .map(cuentaBancariaRepositoryPort::guardar)
                .orElseThrow(() -> new CuentaNoEncontradaException(idCuenta));
    }
}
