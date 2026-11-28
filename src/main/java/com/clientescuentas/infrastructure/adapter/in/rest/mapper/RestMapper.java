package com.clientescuentas.infrastructure.adapter.in.rest.mapper;

import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.domain.ports.in.CrearCuentaCommand;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.ClienteResponse;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.CrearCuentaRequest;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.CuentaBancariaResponse;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.TipoCuenta;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RestMapper {

    public ClienteResponse aClienteResponse(Cliente cliente) {
        List<CuentaBancariaResponse> cuentas = cliente.cuentas().stream()
                .map(this::aCuentaBancariaResponse)
                .toList();

        return new ClienteResponse(cliente.dni(), cuentas)
                .nombre(cliente.nombre())
                .apellido1(cliente.apellido1())
                .apellido2(cliente.apellido2())
                .fechaNacimiento(cliente.fechaNacimiento());
    }

    public CuentaBancariaResponse aCuentaBancariaResponse(CuentaBancaria cuenta) {
        return new CuentaBancariaResponse(
                cuenta.id(),
                cuenta.dniCliente(),
                aTipoCuentaDto(cuenta.tipoCuenta()),
                cuenta.total()
        );
    }

    public CrearCuentaCommand aCrearCuentaCommand(CrearCuentaRequest request) {
        return new CrearCuentaCommand(
                request.getDniCliente(),
                aTipoCuentaDominio(request.getTipoCuenta()),
                request.getTotal()
        );
    }

    private TipoCuenta aTipoCuentaDto(com.clientescuentas.domain.model.TipoCuenta tipoCuenta) {
        return switch (tipoCuenta) {
            case NORMAL -> TipoCuenta.NORMAL;
            case PREMIUM -> TipoCuenta.PREMIUM;
            case JUNIOR -> TipoCuenta.JUNIOR;
        };
    }

    private com.clientescuentas.domain.model.TipoCuenta aTipoCuentaDominio(TipoCuenta tipoCuenta) {
        return switch (tipoCuenta) {
            case NORMAL -> com.clientescuentas.domain.model.TipoCuenta.NORMAL;
            case PREMIUM -> com.clientescuentas.domain.model.TipoCuenta.PREMIUM;
            case JUNIOR -> com.clientescuentas.domain.model.TipoCuenta.JUNIOR;
        };
    }
}
