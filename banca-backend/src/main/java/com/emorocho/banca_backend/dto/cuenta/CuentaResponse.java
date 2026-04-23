package com.emorocho.banca_backend.dto.cuenta;

import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CuentaResponse {
	private Long id;
	private String numeroCuenta;
	private TipoCuenta tipoCuenta;
	private BigDecimal saldoInicial;
	private BigDecimal saldoActual;
	private Boolean estado;
	private String clienteId;
	private String clienteNombre;
}
