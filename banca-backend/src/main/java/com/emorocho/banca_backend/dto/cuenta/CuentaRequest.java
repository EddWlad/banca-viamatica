package com.emorocho.banca_backend.dto.cuenta;

import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CuentaRequest {

	@NotBlank(message = "El numero de cuenta es obligatorio")
	private String numeroCuenta;

	@NotNull(message = "El tipo de cuenta es obligatorio")
	private TipoCuenta tipoCuenta;

	@NotNull(message = "El saldo inicial es obligatorio")
	@DecimalMin(value = "0.00", message = "El saldo inicial no puede ser negativo")
	private BigDecimal saldoInicial;

	@NotNull(message = "El estado es obligatorio")
	private Boolean estado;

	@NotBlank(message = "El clienteId es obligatorio")
	private String clienteId;
}
