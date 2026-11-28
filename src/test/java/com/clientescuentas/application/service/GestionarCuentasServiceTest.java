package com.clientescuentas.application.service;

import com.clientescuentas.domain.exception.CuentaNoEncontradaException;
import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.domain.model.TipoCuenta;
import com.clientescuentas.domain.ports.in.CrearCuentaCommand;
import com.clientescuentas.domain.ports.out.ClienteRepositoryPort;
import com.clientescuentas.domain.ports.out.CuentaBancariaRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestionarCuentasServiceTest {

    @Mock
    private ClienteRepositoryPort clienteRepositoryPort;

    @Mock
    private CuentaBancariaRepositoryPort cuentaBancariaRepositoryPort;

    private GestionarCuentasService service;

    @BeforeEach
    void setUp() {
        service = new GestionarCuentasService(clienteRepositoryPort, cuentaBancariaRepositoryPort);
    }

    @Test
    void deberiaCrearCuentaSinDuplicarClienteCuandoYaExiste() {
        CrearCuentaCommand comando = new CrearCuentaCommand("11111111A", TipoCuenta.NORMAL, 50000.0);
        CuentaBancaria persistida = new CuentaBancaria(8L, "11111111A", TipoCuenta.NORMAL, 50000.0);
        when(clienteRepositoryPort.existePorDni("11111111A")).thenReturn(true);
        when(cuentaBancariaRepositoryPort.guardar(any(CuentaBancaria.class))).thenReturn(persistida);

        CuentaBancaria resultado = service.crearCuenta(comando);

        assertThat(resultado).isEqualTo(persistida);
        verify(clienteRepositoryPort, never()).guardar(any(Cliente.class));
        verify(cuentaBancariaRepositoryPort).guardar(CuentaBancaria.nueva("11111111A", TipoCuenta.NORMAL, 50000.0));
    }

    @Test
    void deberiaCrearClienteAutomaticamenteAlDarDeAltaCuentaParaDniInexistente() {
        CrearCuentaCommand comando = new CrearCuentaCommand("99999999Z", TipoCuenta.PREMIUM, 90000.0);
        CuentaBancaria persistida = new CuentaBancaria(8L, "99999999Z", TipoCuenta.PREMIUM, 90000.0);
        when(clienteRepositoryPort.existePorDni("99999999Z")).thenReturn(false);
        when(clienteRepositoryPort.guardar(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cuentaBancariaRepositoryPort.guardar(any(CuentaBancaria.class))).thenReturn(persistida);

        CuentaBancaria resultado = service.crearCuenta(comando);

        assertThat(resultado).isEqualTo(persistida);

        ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepositoryPort).guardar(clienteCaptor.capture());
        assertThat(clienteCaptor.getValue().dni()).isEqualTo("99999999Z");
        assertThat(clienteCaptor.getValue().cuentas()).isEmpty();

        verify(cuentaBancariaRepositoryPort).guardar(CuentaBancaria.nueva("99999999Z", TipoCuenta.PREMIUM, 90000.0));
    }

    @Test
    void deberiaActualizarTotalDeCuentaExistente() {
        CuentaBancaria existente = new CuentaBancaria(1L, "11111111A", TipoCuenta.PREMIUM, 150000.0);
        CuentaBancaria actualizada = new CuentaBancaria(1L, "11111111A", TipoCuenta.PREMIUM, 180000.0);
        when(cuentaBancariaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(existente));
        when(cuentaBancariaRepositoryPort.guardar(actualizada)).thenReturn(actualizada);

        CuentaBancaria resultado = service.actualizarTotal(1L, 180000.0);

        assertThat(resultado.total()).isEqualTo(180000.0);
        verify(cuentaBancariaRepositoryPort).guardar(actualizada);
    }

    @Test
    void deberiaLanzarCuentaNoEncontradaAlActualizarCuentaInexistente() {
        when(cuentaBancariaRepositoryPort.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizarTotal(999L, 1000.0))
                .isInstanceOf(CuentaNoEncontradaException.class)
                .hasMessageContaining("999");
        verify(cuentaBancariaRepositoryPort, never()).guardar(any(CuentaBancaria.class));
    }
}
