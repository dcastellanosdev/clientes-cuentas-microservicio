package com.clientescuentas.infrastructure.adapter.in.rest;

import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.domain.ports.in.GestionarCuentasUseCase;
import com.clientescuentas.infrastructure.adapter.in.rest.api.CuentasApi;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.ActualizarTotalCuentaRequest;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.CrearCuentaRequest;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.CuentaBancariaResponse;
import com.clientescuentas.infrastructure.adapter.in.rest.mapper.RestMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CuentasController implements CuentasApi {

    private final GestionarCuentasUseCase gestionarCuentasUseCase;
    private final RestMapper restMapper;

    public CuentasController(GestionarCuentasUseCase gestionarCuentasUseCase, RestMapper restMapper) {
        this.gestionarCuentasUseCase = gestionarCuentasUseCase;
        this.restMapper = restMapper;
    }

    @Override
    public ResponseEntity<CuentaBancariaResponse> crearCuenta(CrearCuentaRequest crearCuentaRequest) {
        CuentaBancaria creada = gestionarCuentasUseCase.crearCuenta(
                restMapper.aCrearCuentaCommand(crearCuentaRequest)
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restMapper.aCuentaBancariaResponse(creada));
    }

    @Override
    public ResponseEntity<CuentaBancariaResponse> actualizarTotalCuenta(
            Long idCuenta,
            ActualizarTotalCuentaRequest actualizarTotalCuentaRequest
    ) {
        CuentaBancaria actualizada = gestionarCuentasUseCase.actualizarTotal(
                idCuenta,
                actualizarTotalCuentaRequest.getTotal()
        );
        return ResponseEntity.ok(restMapper.aCuentaBancariaResponse(actualizada));
    }
}
