package com.clientescuentas.infrastructure.adapter.in.rest;

import com.clientescuentas.domain.ports.in.ConsultarClientesUseCase;
import com.clientescuentas.infrastructure.adapter.in.rest.api.ClientesApi;
import com.clientescuentas.infrastructure.adapter.in.rest.dto.ClienteResponse;
import com.clientescuentas.infrastructure.adapter.in.rest.mapper.RestMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ClientesController implements ClientesApi {

    private final ConsultarClientesUseCase consultarClientesUseCase;
    private final RestMapper restMapper;

    public ClientesController(ConsultarClientesUseCase consultarClientesUseCase, RestMapper restMapper) {
        this.consultarClientesUseCase = consultarClientesUseCase;
        this.restMapper = restMapper;
    }

    @Override
    public ResponseEntity<List<ClienteResponse>> obtenerClientes() {
        List<ClienteResponse> respuesta = consultarClientesUseCase.obtenerTodos().stream()
                .map(restMapper::aClienteResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    @Override
    public ResponseEntity<List<ClienteResponse>> obtenerClientesMayoresDeEdad() {
        List<ClienteResponse> respuesta = consultarClientesUseCase.obtenerMayoresDeEdad().stream()
                .map(restMapper::aClienteResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    @Override
    public ResponseEntity<List<ClienteResponse>> obtenerClientesConCuentaSuperiorA(Double cantidad) {
        List<ClienteResponse> respuesta = consultarClientesUseCase.obtenerConCuentaSuperiorA(cantidad).stream()
                .map(restMapper::aClienteResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    @Override
    public ResponseEntity<ClienteResponse> obtenerClientePorDni(String dni) {
        return ResponseEntity.ok(restMapper.aClienteResponse(consultarClientesUseCase.obtenerPorDni(dni)));
    }
}
