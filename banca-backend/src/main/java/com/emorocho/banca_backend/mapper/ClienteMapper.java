package com.emorocho.banca_backend.mapper;

import com.emorocho.banca_backend.dto.cliente.ClienteRequest;
import com.emorocho.banca_backend.dto.cliente.ClienteResponse;
import com.emorocho.banca_backend.entity.Cliente;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ClienteMapper {

	public Cliente toEntity(ClienteRequest request) {
		Cliente cliente = new Cliente();
		applyToEntity(request, cliente);
		return cliente;
	}

	public void applyToEntity(ClienteRequest request, Cliente cliente) {
		cliente.setNombre(request.getNombre());
		cliente.setGenero(request.getGenero());
		cliente.setEdad(request.getEdad());
		cliente.setIdentificacion(request.getIdentificacion());
		cliente.setDireccion(request.getDireccion());
		cliente.setTelefono(request.getTelefono());
		if (StringUtils.hasText(request.getClienteId())) {
			cliente.setClienteId(request.getClienteId());
		}
		cliente.setContrasena(request.getContrasena());
		cliente.setEstado(request.getEstado());
	}

	public ClienteResponse toResponse(Cliente cliente) {
		return ClienteResponse.builder()
			.id(cliente.getId())
			.nombre(cliente.getNombre())
			.genero(cliente.getGenero())
			.edad(cliente.getEdad())
			.identificacion(cliente.getIdentificacion())
			.direccion(cliente.getDireccion())
			.telefono(cliente.getTelefono())
			.clienteId(cliente.getClienteId())
			.estado(cliente.getEstado())
			.build();
	}
}
