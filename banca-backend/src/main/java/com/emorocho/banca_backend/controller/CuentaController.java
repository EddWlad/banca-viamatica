package com.emorocho.banca_backend.controller;

import com.emorocho.banca_backend.dto.common.ApiResponse;
import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.dto.cuenta.CuentaRequest;
import com.emorocho.banca_backend.dto.cuenta.CuentaResponse;
import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import com.emorocho.banca_backend.service.CuentaService;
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
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

	private final CuentaService cuentaService;

	@PostMapping
	public ResponseEntity<ApiResponse<CuentaResponse>> create(@Valid @RequestBody CuentaRequest request) {
		CuentaResponse response = cuentaService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.of(HttpStatus.CREATED.value(), "Cuenta creada exitosamente", response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<CuentaResponse>>> findAll(
		@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam(required = false) String sortBy,
		@RequestParam(required = false) String sortDirection,
		@RequestParam(required = false) String numeroCuenta,
		@RequestParam(required = false) String clienteId,
		@RequestParam(required = false) TipoCuenta tipoCuenta,
		@RequestParam(required = false) Boolean estado
	) {
		PageResponse<CuentaResponse> response = cuentaService.findAll(
			page, size, sortBy, sortDirection, numeroCuenta, clienteId, tipoCuenta, estado
		);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cuentas listadas correctamente", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<CuentaResponse>> findById(@PathVariable Long id) {
		CuentaResponse response = cuentaService.findById(id);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cuenta encontrada", response));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<CuentaResponse>> update(
		@PathVariable Long id,
		@Valid @RequestBody CuentaRequest request
	) {
		CuentaResponse response = cuentaService.update(id, request);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cuenta actualizada exitosamente", response));
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<CuentaResponse>> patch(
		@PathVariable Long id,
		@Valid @RequestBody CuentaRequest request
	) {
		CuentaResponse response = cuentaService.update(id, request);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cuenta actualizada exitosamente", response));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		cuentaService.delete(id);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Cuenta eliminada logicamente", null));
	}
}
