package com.emorocho.banca_backend.controller;

import com.emorocho.banca_backend.dto.cliente.ClienteRequest;
import com.emorocho.banca_backend.dto.cliente.ClienteResponse;
import com.emorocho.banca_backend.dto.common.ApiResponse;
import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

	private final ClienteService clienteService;

	@PostMapping
	public ResponseEntity<ApiResponse<ClienteResponse>> create(@Valid @RequestBody ClienteRequest request) {
		ClienteResponse response = clienteService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.of(HttpStatus.CREATED.value(), "Cliente creado exitosamente", response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<ClienteResponse>>> findAll(
		@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam(required = false) String sortBy,
		@RequestParam(required = false) String sortDirection,
		@RequestParam(required = false) String nombre,
		@RequestParam(required = false) String identificacion,
		@RequestParam(required = false) Boolean estado
	) {
		PageResponse<ClienteResponse> response = clienteService.findAll(
			page, size, sortBy, sortDirection, nombre, identificacion, estado
		);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Clientes listados correctamente", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ClienteResponse>> findById(@PathVariable Long id) {
		ClienteResponse response = clienteService.findById(id);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cliente encontrado", response));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<ClienteResponse>> update(
		@PathVariable Long id,
		@Valid @RequestBody ClienteRequest request
	) {
		ClienteResponse response = clienteService.update(id, request);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cliente actualizado exitosamente", response));
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<ClienteResponse>> patch(
		@PathVariable Long id,
		@Valid @RequestBody ClienteRequest request
	) {
		ClienteResponse response = clienteService.update(id, request);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cliente actualizado exitosamente", response));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		clienteService.delete(id);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cliente eliminado logicamente", null));
	}
}
