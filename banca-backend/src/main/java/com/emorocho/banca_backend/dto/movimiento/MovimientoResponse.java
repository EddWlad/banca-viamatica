package com.emorocho.banca_backend.dto.movimiento;

import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class MovimientoResponse {
	private Long id;
	private LocalDateTime fecha;
	private TipoMovimiento tipoMovimiento;
	private BigDecimal valor;
	private BigDecimal saldo;
	private Boolean estado;
	private String numeroCuenta;
	private String clienteId;
	private String clienteNombre;
}
