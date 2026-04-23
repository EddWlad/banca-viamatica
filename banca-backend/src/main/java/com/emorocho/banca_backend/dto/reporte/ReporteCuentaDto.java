package com.emorocho.banca_backend.dto.reporte;

import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class ReporteCuentaDto {
	private String numeroCuenta;
	private TipoCuenta tipoCuenta;
	private BigDecimal saldoInicial;
	private BigDecimal saldoActual;
	private Boolean estado;
	private List<ReporteMovimientoDto> movimientos;
	private BigDecimal totalCreditos;
	private BigDecimal totalDebitos;
}
