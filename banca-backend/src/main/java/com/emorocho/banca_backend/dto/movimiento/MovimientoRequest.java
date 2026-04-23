package com.emorocho.banca_backend.dto.movimiento;

import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class MovimientoRequest {

	@NotBlank(message = "El numero de cuenta es obligatorio")
	private String numeroCuenta;

	@NotNull(message = "El tipo de movimiento es obligatorio")
	private TipoMovimiento tipoMovimiento;

	@NotNull(message = "El valor del movimiento es obligatorio")
	@DecimalMin(value = "0.01", message = "El valor del movimiento debe ser mayor a cero")
	private BigDecimal valor;

	private LocalDateTime fecha;

	@NotNull(message = "El estado es obligatorio")
	private Boolean estado;
}
