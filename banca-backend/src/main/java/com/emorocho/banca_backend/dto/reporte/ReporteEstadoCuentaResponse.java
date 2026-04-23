package com.emorocho.banca_backend.dto.reporte;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class ReporteEstadoCuentaResponse {
	private String clienteId;
	private String clienteNombre;
	private LocalDate fechaInicio;
	private LocalDate fechaFin;
	private List<ReporteCuentaDto> cuentas;
	private BigDecimal totalCreditos;
	private BigDecimal totalDebitos;
}
