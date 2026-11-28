package com.clientescuentas.infrastructure.adapter.out.persistence;

import com.clientescuentas.domain.exception.CuentaNoEncontradaException;
import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.domain.ports.out.CuentaBancariaRepositoryPort;
import com.clientescuentas.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import com.clientescuentas.infrastructure.adapter.out.persistence.entity.CuentaBancariaEntity;
import com.clientescuentas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.clientescuentas.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import com.clientescuentas.infrastructure.adapter.out.persistence.repository.CuentaBancariaJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CuentaBancariaPersistenceAdapter implements CuentaBancariaRepositoryPort {

    private final CuentaBancariaJpaRepository cuentaBancariaJpaRepository;
    private final ClienteJpaRepository clienteJpaRepository;
    private final PersistenceMapper persistenceMapper;

    public CuentaBancariaPersistenceAdapter(
            CuentaBancariaJpaRepository cuentaBancariaJpaRepository,
            ClienteJpaRepository clienteJpaRepository,
            PersistenceMapper persistenceMapper
    ) {
        this.cuentaBancariaJpaRepository = cuentaBancariaJpaRepository;
        this.clienteJpaRepository = clienteJpaRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public Optional<CuentaBancaria> buscarPorId(Long idCuenta) {
        return cuentaBancariaJpaRepository.findById(idCuenta)
                .map(persistenceMapper::aDominio);
    }

    @Override
    public CuentaBancaria guardar(CuentaBancaria cuentaBancaria) {
        CuentaBancariaEntity entity;
        if (cuentaBancaria.id() != null) {
            entity = cuentaBancariaJpaRepository.findById(cuentaBancaria.id())
                    .orElseThrow(() -> new CuentaNoEncontradaException(cuentaBancaria.id()));
            entity.setTipoCuenta(cuentaBancaria.tipoCuenta());
            entity.setTotal(cuentaBancaria.total());
        } else {
            // Referencia lazy por PK para enlazar la FK sin ejecutar un SELECT adicional sobre CLIENTES
            ClienteEntity clienteRef = clienteJpaRepository.getReferenceById(cuentaBancaria.dniCliente());
            entity = CuentaBancariaEntity.builder()
                    .cliente(clienteRef)
                    .dniCliente(cuentaBancaria.dniCliente())
                    .tipoCuenta(cuentaBancaria.tipoCuenta())
                    .total(cuentaBancaria.total())
                    .build();
        }
        CuentaBancariaEntity guardada = cuentaBancariaJpaRepository.save(entity);
        return persistenceMapper.aDominio(guardada);
    }
}
