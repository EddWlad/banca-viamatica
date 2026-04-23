package com.emorocho.banca_backend.controller;

import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import com.emorocho.banca_backend.repository.ClienteRepository;
import com.emorocho.banca_backend.repository.CuentaRepository;
import com.emorocho.banca_backend.repository.MovimientoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovimientoControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private CuentaRepository cuentaRepository;

	@Autowired
	private MovimientoRepository movimientoRepository;

	private Cuenta cuentaTest;

	@BeforeEach
	void setup() {
		Cliente cliente = new Cliente();
		cliente.setNombre("Mariana Montalvo");
		cliente.setGenero("FEMENINO");
		cliente.setEdad(32);
		cliente.setIdentificacion("1212121212");
		cliente.setDireccion("Amazonas y NNUU");
		cliente.setTelefono("0987654321");
		cliente.setClienteId("CLI-MARIANA");
		cliente.setContrasena("5789");
		cliente.setEstado(true);
		Cliente clienteSaved = clienteRepository.save(cliente);

		Cuenta cuenta = new Cuenta();
		cuenta.setNumeroCuenta("225487");
		cuenta.setTipoCuenta(TipoCuenta.CORRIENTE);
		cuenta.setSaldoInicial(new BigDecimal("500.00"));
		cuenta.setSaldoActual(new BigDecimal("500.00"));
		cuenta.setEstado(true);
		cuenta.setCliente(clienteSaved);
		cuentaTest = cuentaRepository.save(cuenta);
	}

	@AfterEach
	void tearDown() {
		movimientoRepository.deleteAll();
		cuentaRepository.deleteAll();
		clienteRepository.deleteAll();
	}

	@Test
	void shouldFailWithInsufficientBalance() throws Exception {
		Map<String, Object> request = Map.of(
			"numeroCuenta", cuentaTest.getNumeroCuenta(),
			"tipoMovimiento", "DEBITO",
			"valor", new BigDecimal("900.00"),
			"fecha", LocalDateTime.now().toString(),
			"estado", true
		);

		mockMvc.perform(post("/movimientos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Saldo no disponible"));
	}

	@Test
	void shouldFailWhenDailyWithdrawalLimitIsExceeded() throws Exception {
		Map<String, Object> credit = Map.of(
			"numeroCuenta", cuentaTest.getNumeroCuenta(),
			"tipoMovimiento", "CREDITO",
			"valor", new BigDecimal("2000.00"),
			"fecha", LocalDateTime.now().minusMinutes(1).toString(),
			"estado", true
		);

		Map<String, Object> firstDebit = Map.of(
			"numeroCuenta", cuentaTest.getNumeroCuenta(),
			"tipoMovimiento", "DEBITO",
			"valor", new BigDecimal("600.00"),
			"fecha", LocalDateTime.now().toString(),
			"estado", true
		);

		Map<String, Object> secondDebit = Map.of(
			"numeroCuenta", cuentaTest.getNumeroCuenta(),
			"tipoMovimiento", "DEBITO",
			"valor", new BigDecimal("500.00"),
			"fecha", LocalDateTime.now().plusMinutes(1).toString(),
			"estado", true
		);

		mockMvc.perform(post("/movimientos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(credit)))
			.andExpect(status().isCreated());

		mockMvc.perform(post("/movimientos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(firstDebit)))
			.andExpect(status().isCreated());

		mockMvc.perform(post("/movimientos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(secondDebit)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Cupo diario excedido"));
	}
}
