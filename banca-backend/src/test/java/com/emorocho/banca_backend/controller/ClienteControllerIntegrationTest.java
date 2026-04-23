package com.emorocho.banca_backend.controller;

import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.repository.ClienteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.matchesPattern;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ClienteRepository clienteRepository;

	@AfterEach
	void tearDown() {
		clienteRepository.deleteAll();
	}

	@Test
	void shouldCreateClienteSuccessfully() throws Exception {
		Map<String, Object> request = Map.of(
			"nombre", "Jose Lema",
			"genero", "MASCULINO",
			"edad", 35,
			"identificacion", "1717171717",
			"direccion", "Otavalo sn y principal",
			"telefono", "098254785",
			"contrasena", "1234",
			"estado", true
		);

		mockMvc.perform(post("/clientes")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.status").value(201))
			.andExpect(jsonPath("$.message").value("Cliente creado exitosamente"))
			.andExpect(jsonPath("$.data.clienteId").value(matchesPattern("CLI-\\d{4}")))
			.andExpect(jsonPath("$.data.identificacion").value("1717171717"));
	}

	@Test
	void shouldFailWhenIdentificacionAlreadyExists() throws Exception {
		Cliente cliente = new Cliente();
		cliente.setNombre("Cliente existente");
		cliente.setGenero("MASCULINO");
		cliente.setEdad(30);
		cliente.setIdentificacion("1717171717");
		cliente.setDireccion("Quito");
		cliente.setTelefono("0999999999");
		cliente.setClienteId("CLI-DUP");
		cliente.setContrasena("1234");
		cliente.setEstado(true);
		clienteRepository.save(cliente);

		Map<String, Object> request = Map.of(
			"nombre", "Otro Cliente",
			"genero", "FEMENINO",
			"edad", 28,
			"identificacion", "1717171717",
			"direccion", "Guayaquil",
			"telefono", "0988888888",
			"contrasena", "9999",
			"estado", true
		);

		mockMvc.perform(post("/clientes")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.message").value("Ya existe un cliente con la identificacion proporcionada"));
	}
}
