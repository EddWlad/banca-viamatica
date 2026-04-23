package com.emorocho.banca_backend.mapper;

import com.emorocho.banca_backend.dto.cuenta.CuentaRequest;
import com.emorocho.banca_backend.dto.cuenta.CuentaResponse;
import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.entity.Cuenta;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

	public Cuenta toEntity(CuentaRequest request, Cliente cliente) {
		Cuenta cuenta = new Cuenta();
		applyToEntity(request, cuenta, cliente);
		return cuenta;
	}

	public void applyToEntity(CuentaRequest request, Cuenta cuenta, Cliente cliente) {
		cuenta.setNumeroCuenta(request.getNumeroCuenta());
		cuenta.setTipoCuenta(request.getTipoCuenta());
		cuenta.setSaldoInicial(request.getSaldoInicial());
		cuenta.setEstado(request.getEstado());
		cuenta.setCliente(cliente);
		if (cuenta.getSaldoActual() == null) {
			cuenta.setSaldoActual(request.getSaldoInicial());
		}
	}

	public CuentaResponse toResponse(Cuenta cuenta) {
		return CuentaResponse.builder()
			.id(cuenta.getId())
			.numeroCuenta(cuenta.getNumeroCuenta())
			.tipoCuenta(cuenta.getTipoCuenta())
			.saldoInicial(cuenta.getSaldoInicial())
			.saldoActual(cuenta.getSaldoActual())
			.estado(cuenta.getEstado())
			.clienteId(cuenta.getCliente().getClienteId())
			.clienteNombre(cuenta.getCliente().getNombre())
			.build();
	}
}
