package com.clientescuentas.infrastructure.adapter.out.persistence.mapper;

import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import com.clientescuentas.infrastructure.adapter.out.persistence.entity.CuentaBancariaEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PersistenceMapper {

    public Cliente aDominio(ClienteEntity entity) {
        List<CuentaBancaria> cuentas = entity.getCuentas() == null
                ? List.of()
                : entity.getCuentas().stream()
                .map(this::aDominio)
                .toList();

        return new Cliente(
                entity.getDni(),
                entity.getNombre(),
                entity.getApellido1(),
                entity.getApellido2(),
                entity.getFechaNacimiento(),
                cuentas
        );
    }

    public ClienteEntity aEntidad(Cliente cliente) {
        return ClienteEntity.builder()
                .dni(cliente.dni())
                .nombre(cliente.nombre())
                .apellido1(cliente.apellido1())
                .apellido2(cliente.apellido2())
                .fechaNacimiento(cliente.fechaNacimiento())
                .build();
    }

    public CuentaBancaria aDominio(CuentaBancariaEntity entity) {
        String dni = entity.getDniCliente() != null
                ? entity.getDniCliente()
                : entity.getCliente().getDni();

        return new CuentaBancaria(
                entity.getId(),
                dni,
                entity.getTipoCuenta(),
                entity.getTotal()
        );
    }
}
