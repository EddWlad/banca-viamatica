package com.emorocho.banca_backend.dto.reporte;

import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class ReporteMovimientoDto {
	private LocalDateTime fecha;
	private TipoMovimiento tipoMovimiento;
	private BigDecimal movimiento;
	private BigDecimal saldoDisponible;
}
