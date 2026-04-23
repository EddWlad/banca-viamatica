package com.emorocho.banca_backend.controller;

import com.emorocho.banca_backend.dto.common.ApiResponse;
import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoRequest;
import com.emorocho.banca_backend.dto.movimiento.MovimientoResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoUpdateRequest;
import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import com.emorocho.banca_backend.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

	private final MovimientoService movimientoService;

	@PostMapping
	public ResponseEntity<ApiResponse<MovimientoResponse>> create(@Valid @RequestBody MovimientoRequest request) {
		MovimientoResponse response = movimientoService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.of(HttpStatus.CREATED.value(), "Movimiento creado exitosamente", response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<MovimientoResponse>>> findAll(
		@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam(required = false) String sortBy,
		@RequestParam(required = false) String sortDirection,
		@RequestParam(required = false) String numeroCuenta,
		@RequestParam(required = false) TipoMovimiento tipoMovimiento,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta
	) {
		PageResponse<MovimientoResponse> response = movimientoService.findAll(
			page, size, sortBy, sortDirection, numeroCuenta, tipoMovimiento, fechaDesde, fechaHasta
		);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Movimientos listados correctamente", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<MovimientoResponse>> findById(@PathVariable Long id) {
		MovimientoResponse response = movimientoService.findById(id);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Movimiento encontrado", response));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<MovimientoResponse>> update(
		@PathVariable Long id,
		@Valid @RequestBody MovimientoUpdateRequest request
	) {
		MovimientoResponse response = movimientoService.update(id, request);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Movimiento actualizado exitosamente", response));
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<MovimientoResponse>> patch(
		@PathVariable Long id,
		@Valid @RequestBody MovimientoUpdateRequest request
	) {
		MovimientoResponse response = movimientoService.update(id, request);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Movimiento actualizado exitosamente", response));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		movimientoService.delete(id);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Movimiento eliminado logicamente", null));
	}
}
