package com.emorocho.banca_backend.controller;

import com.emorocho.banca_backend.dto.common.ApiResponse;
import com.emorocho.banca_backend.dto.reporte.ReporteEstadoCuentaResponse;
import com.emorocho.banca_backend.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

	private final ReporteService reporteService;

	@GetMapping
	public ResponseEntity<ApiResponse<ReporteEstadoCuentaResponse>> getEstadoCuenta(
		@RequestParam String clienteId,
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
	) {
		ReporteEstadoCuentaResponse response = reporteService.generateEstadoCuenta(clienteId, fechaInicio, fechaFin);
		return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK.value(), "Reporte generado correctamente", response));
	}
}
