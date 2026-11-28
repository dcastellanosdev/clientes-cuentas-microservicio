package com.clientescuentas.application.service;

import com.clientescuentas.domain.exception.ClienteNoEncontradoException;
import com.clientescuentas.domain.model.Cliente;
import com.clientescuentas.domain.model.CuentaBancaria;
import com.clientescuentas.domain.model.TipoCuenta;
import com.clientescuentas.domain.ports.out.ClienteRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarClientesServiceTest {

    private static final Clock RELOJ_FIJO = Clock.fixed(Instant.parse("2026-05-09T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private ClienteRepositoryPort clienteRepositoryPort;

    private ConsultarClientesService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarClientesService(clienteRepositoryPort, RELOJ_FIJO);
    }

    @Test
    void deberiaDevolverTodosLosClientesConSusCuentas() {
        Cliente juan = crearClienteEjemplo("11111111A", LocalDate.of(1959, 9, 12), 150000.0);
        when(clienteRepositoryPort.buscarTodosConCuentas()).thenReturn(List.of(juan));

        List<Cliente> resultado = service.obtenerTodos();

        assertThat(resultado).containsExactly(juan);
        verify(clienteRepositoryPort).buscarTodosConCuentas();
    }

    @Test
    void deberiaCalcularFechaLimiteConRelojFijoYDelegarFiltroMayoresDeEdad() {
        LocalDate fechaLimiteEsperada = LocalDate.of(2008, 5, 9);
        Cliente adulto = crearClienteEjemplo("22222222B", LocalDate.of(1985, 3, 1), 50000.0);
        when(clienteRepositoryPort.buscarMayoresDeEdadConCuentas(fechaLimiteEsperada))
                .thenReturn(List.of(adulto));

        List<Cliente> resultado = service.obtenerMayoresDeEdad();

        assertThat(resultado).containsExactly(adulto);
        verify(clienteRepositoryPort).buscarMayoresDeEdadConCuentas(fechaLimiteEsperada);
    }

    @Test
    void deberiaDelegarFiltroPorSumaDeCuentasSuperiorACantidad() {
        Cliente maria = crearClienteEjemplo("55555555E", LocalDate.of(1999, 8, 8), 120000.0);
        when(clienteRepositoryPort.buscarConSumaCuentasSuperiorA(100000.0))
                .thenReturn(List.of(maria));

        List<Cliente> resultado = service.obtenerConCuentaSuperiorA(100000.0);

        assertThat(resultado).containsExactly(maria);
        verify(clienteRepositoryPort).buscarConSumaCuentasSuperiorA(100000.0);
    }

    @Test
    void deberiaRechazarCantidadNegativaAlFiltrarPorSaldo() {
        assertThatThrownBy(() -> service.obtenerConCuentaSuperiorA(-1.0))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(clienteRepositoryPort);
    }

    @Test
    void deberiaDevolverClientePorDniCuandoExiste() {
        Cliente juan = crearClienteEjemplo("11111111A", LocalDate.of(1959, 9, 12), 150000.0);
        when(clienteRepositoryPort.buscarPorDniConCuentas("11111111A")).thenReturn(Optional.of(juan));

        Cliente resultado = service.obtenerPorDni("11111111A");

        assertThat(resultado).isEqualTo(juan);
        verify(clienteRepositoryPort).buscarPorDniConCuentas("11111111A");
    }

    @Test
    void deberiaLanzarClienteNoEncontradoCuandoDniNoExiste() {
        when(clienteRepositoryPort.buscarPorDniConCuentas("00000000X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorDni("00000000X"))
                .isInstanceOf(ClienteNoEncontradoException.class)
                .hasMessageContaining("00000000X");
    }

    private Cliente crearClienteEjemplo(String dni, LocalDate fechaNacimiento, double saldo) {
        CuentaBancaria cuenta = new CuentaBancaria(1L, dni, TipoCuenta.PREMIUM, saldo);
        return new Cliente(dni, "Nombre", "Apellido1", "Apellido2", fechaNacimiento, List.of(cuenta));
    }
}
