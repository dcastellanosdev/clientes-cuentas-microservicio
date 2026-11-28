package com.clientescuentas.infrastructure.adapter.in.rest;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientesCuentasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deberiaDevolverLosCincoClientesInicialesConSusCuentas() throws Exception {
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].dni", containsInAnyOrder(
                        "11111111A", "22222222B", "33333333C", "44444444D", "55555555E")))
                .andExpect(jsonPath("$[0].dni").value("11111111A"))
                .andExpect(jsonPath("$[0].cuentas", hasSize(2)))
                .andExpect(jsonPath("$[1].dni").value("22222222B"))
                .andExpect(jsonPath("$[1].cuentas", hasSize(2)))
                .andExpect(jsonPath("$[2].dni").value("33333333C"))
                .andExpect(jsonPath("$[2].cuentas", hasSize(1)));
    }

    @Test
    void deberiaDevolverSoloLosCuatroClientesMayoresDeEdadExcluyendoMenor() throws Exception {
        mockMvc.perform(get("/clientes/mayores-de-edad"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].dni", containsInAnyOrder(
                        "11111111A", "22222222B", "44444444D", "55555555E")))
                .andExpect(jsonPath("$[*].dni", not(containsInAnyOrder("33333333C"))));
    }

    @Test
    void deberiaFiltrarClientesCuyaSumaAgregadaDeCuentasSupereLaCantidad() throws Exception {
        mockMvc.perform(get("/clientes/con-cuenta-superior-a/{cantidad}", 100000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].dni", containsInAnyOrder("11111111A", "55555555E")))
                .andExpect(jsonPath("$[0].cuentas", hasSize(2)));

        // 22222222B suma 50000 + 300 = 50300 (> 50000), validando la agregación SUM en BD
        mockMvc.perform(get("/clientes/con-cuenta-superior-a/{cantidad}", 50000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].dni", containsInAnyOrder(
                        "11111111A", "22222222B", "44444444D", "55555555E")));

        mockMvc.perform(get("/clientes/con-cuenta-superior-a/{cantidad}", 170000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void deberiaCrearCuentaParaClienteExistenteYPersistirAsociacion() throws Exception {
        String body = """
                {
                  "dniCliente": "11111111A",
                  "tipoCuenta": "NORMAL",
                  "total": 50000
                }
                """;

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", greaterThan(7)))
                .andExpect(jsonPath("$.dniCliente").value("11111111A"))
                .andExpect(jsonPath("$.tipoCuenta").value("NORMAL"))
                .andExpect(jsonPath("$.total").value(50000.0));

        // Limpiamos el contexto de persistencia para simular una petición HTTP independiente contra BD
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/clientes/{dni}", "11111111A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.cuentas", hasSize(3)));
    }

    @Test
    void deberiaCrearCuentaYClienteNuevoAutomaticamenteCuandoDniNoExiste() throws Exception {
        String body = """
                {
                  "dniCliente": "99999999Z",
                  "tipoCuenta": "PREMIUM",
                  "total": 250000
                }
                """;

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", greaterThan(7)))
                .andExpect(jsonPath("$.dniCliente").value("99999999Z"))
                .andExpect(jsonPath("$.tipoCuenta").value("PREMIUM"))
                .andExpect(jsonPath("$.total").value(250000.0));

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/clientes/{dni}", "99999999Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("99999999Z"))
                .andExpect(jsonPath("$.cuentas", hasSize(1)))
                .andExpect(jsonPath("$.cuentas[0].tipoCuenta").value("PREMIUM"))
                .andExpect(jsonPath("$.cuentas[0].total").value(250000.0));
    }

    @Test
    void deberiaActualizarSaldoDeCuentaExistenteYPersistirCambio() throws Exception {
        String body = """
                {
                  "total": 180000
                }
                """;

        mockMvc.perform(put("/cuentas/{idCuenta}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.dniCliente").value("11111111A"))
                .andExpect(jsonPath("$.tipoCuenta").value("PREMIUM"))
                .andExpect(jsonPath("$.total").value(180000.0));

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/clientes/{dni}", "11111111A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentas[0].id").value(1))
                .andExpect(jsonPath("$.cuentas[0].total").value(180000.0));
    }

    @Test
    void deberiaDevolverClientePorDniConTodasSusCuentas() throws Exception {
        mockMvc.perform(get("/clientes/{dni}", "22222222B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("22222222B"))
                .andExpect(jsonPath("$.nombre").value("Raúl"))
                .andExpect(jsonPath("$.apellido1").value("Canales"))
                .andExpect(jsonPath("$.apellido2").value("Rodríguez"))
                .andExpect(jsonPath("$.fechaNacimiento").value("1985-03-01"))
                .andExpect(jsonPath("$.cuentas", hasSize(2)))
                .andExpect(jsonPath("$.cuentas[0].tipoCuenta").value("NORMAL"))
                .andExpect(jsonPath("$.cuentas[0].total").value(50000.0))
                .andExpect(jsonPath("$.cuentas[1].tipoCuenta").value("JUNIOR"))
                .andExpect(jsonPath("$.cuentas[1].total").value(300.0));
    }

    @Test
    void deberiaDevolver404ProblemDetailCuandoDniNoExiste() throws Exception {
        mockMvc.perform(get("/clientes/{dni}", "00000000X"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Cliente no encontrado"))
                .andExpect(jsonPath("$.detail", containsString("00000000X")))
                .andExpect(jsonPath("$.instance").value("/clientes/00000000X"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void deberiaDevolver404ProblemDetailCuandoIdCuentaNoExiste() throws Exception {
        String body = """
                {
                  "total": 1000
                }
                """;

        mockMvc.perform(put("/cuentas/{idCuenta}", 9999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Cuenta bancaria no encontrada"))
                .andExpect(jsonPath("$.detail", containsString("9999")))
                .andExpect(jsonPath("$.instance").value("/cuentas/9999"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void deberiaDevolver400ProblemDetailCuandoPayloadDeAltaEsInvalido() throws Exception {
        String body = """
                {
                  "dniCliente": "",
                  "tipoCuenta": "NORMAL",
                  "total": -100
                }
                """;

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Error de validación"))
                .andExpect(jsonPath("$.errors.dniCliente", notNullValue()))
                .andExpect(jsonPath("$.errors.total", notNullValue()));
    }

    @Test
    void deberiaDevolver400ProblemDetailCuandoTipoCuentaEsDesconocido() throws Exception {
        String body = """
                {
                  "dniCliente": "11111111A",
                  "tipoCuenta": "VIP",
                  "total": 5000
                }
                """;

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Petición inválida"));
    }

    @Test
    void deberiaDevolver400ProblemDetailCuandoParametroCantidadEsNegativo() throws Exception {
        mockMvc.perform(get("/clientes/con-cuenta-superior-a/{cantidad}", -10))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", notNullValue()));
    }

    @Test
    void deberiaDevolver400ProblemDetailCuandoActualizacionTieneSaldoNegativo() throws Exception {
        String body = """
                {
                  "total": -50
                }
                """;

        mockMvc.perform(put("/cuentas/{idCuenta}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.total", notNullValue()));
    }
}
