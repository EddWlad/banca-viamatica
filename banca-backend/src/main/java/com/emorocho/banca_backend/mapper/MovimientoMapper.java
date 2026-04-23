package com.emorocho.banca_backend.mapper;

import com.emorocho.banca_backend.dto.movimiento.MovimientoRequest;
import com.emorocho.banca_backend.dto.movimiento.MovimientoResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoUpdateRequest;
import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.Movimiento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class MovimientoMapper {

	public Movimiento toEntity(MovimientoRequest request, Cuenta cuenta, BigDecimal signedAmount, LocalDateTime fecha) {
		Movimiento movimiento = new Movimiento();
		movimiento.setCuenta(cuenta);
		movimiento.setFecha(fecha);
		movimiento.setTipoMovimiento(request.getTipoMovimiento());
		movimiento.setValor(signedAmount);
		movimiento.setEstado(request.getEstado());
		return movimiento;
	}

	public void applyToEntity(
		MovimientoUpdateRequest request,
		Movimiento movimiento,
		BigDecimal signedAmount,
		LocalDateTime fecha
	) {
		movimiento.setFecha(fecha);
		movimiento.setTipoMovimiento(request.getTipoMovimiento());
		movimiento.setValor(signedAmount);
		movimiento.setEstado(request.getEstado());
	}

	public MovimientoResponse toResponse(Movimiento movimiento) {
		return MovimientoResponse.builder()
			.id(movimiento.getId())
			.fecha(movimiento.getFecha())
			.tipoMovimiento(movimiento.getTipoMovimiento())
			.valor(movimiento.getValor())
			.saldo(movimiento.getSaldo())
			.estado(movimiento.getEstado())
			.numeroCuenta(movimiento.getCuenta().getNumeroCuenta())
			.clienteId(movimiento.getCuenta().getCliente().getClienteId())
			.clienteNombre(movimiento.getCuenta().getCliente().getNombre())
			.build();
	}
}
