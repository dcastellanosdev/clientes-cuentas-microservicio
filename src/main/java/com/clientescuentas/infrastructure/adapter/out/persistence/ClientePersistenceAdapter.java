package com.clientescuentas.infrastructure.adapter.out.persistence;

import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.ports.out.ClienteRepositoryPort;
import com.clientescuentas.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import com.clientescuentas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.clientescuentas.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class ClientePersistenceAdapter implements ClienteRepositoryPort {

    private final ClienteJpaRepository clienteJpaRepository;
    private final PersistenceMapper persistenceMapper;

    public ClientePersistenceAdapter(
            ClienteJpaRepository clienteJpaRepository,
            PersistenceMapper persistenceMapper
    ) {
        this.clienteJpaRepository = clienteJpaRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public List<Cliente> buscarTodosConCuentas() {
        return clienteJpaRepository.findAllWithCuentas().stream()
                .map(persistenceMapper::aDominio)
                .toList();
    }

    @Override
    public List<Cliente> buscarMayoresDeEdadConCuentas(LocalDate fechaNacimientoMaxima) {
        return clienteJpaRepository.findMayoresDeEdadWithCuentas(fechaNacimientoMaxima).stream()
                .map(persistenceMapper::aDominio)
                .toList();
    }

    @Override
    public List<Cliente> buscarConSumaCuentasSuperiorA(Double cantidadMinima) {
        return clienteJpaRepository.findConSumaCuentasSuperiorA(cantidadMinima).stream()
                .map(persistenceMapper::aDominio)
                .toList();
    }

    @Override
    public Optional<Cliente> buscarPorDniConCuentas(String dni) {
        return clienteJpaRepository.findByDniWithCuentas(dni)
                .map(persistenceMapper::aDominio);
    }

    @Override
    public boolean existePorDni(String dni) {
        return clienteJpaRepository.existsById(dni);
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        ClienteEntity guardada = clienteJpaRepository.save(persistenceMapper.aEntidad(cliente));
        return persistenceMapper.aDominio(guardada);
    }
}
