package com.emorocho.banca_backend.service.impl;

import com.emorocho.banca_backend.dto.reporte.ReporteCuentaDto;
import com.emorocho.banca_backend.dto.reporte.ReporteEstadoCuentaResponse;
import com.emorocho.banca_backend.dto.reporte.ReporteMovimientoDto;
import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.Movimiento;
import com.emorocho.banca_backend.exception.BusinessException;
import com.emorocho.banca_backend.exception.ResourceNotFoundException;
import com.emorocho.banca_backend.repository.ClienteRepository;
import com.emorocho.banca_backend.repository.CuentaRepository;
import com.emorocho.banca_backend.repository.MovimientoRepository;
import com.emorocho.banca_backend.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

	private final ClienteRepository clienteRepository;
	private final CuentaRepository cuentaRepository;
	private final MovimientoRepository movimientoRepository;

	@Override
	@Transactional(readOnly = true)
	public ReporteEstadoCuentaResponse generateEstadoCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
		if (fechaInicio == null || fechaFin == null || fechaInicio.isAfter(fechaFin)) {
			throw new BusinessException("El rango de fechas es invalido");
		}

		Cliente cliente = clienteRepository.findByClienteIdIgnoreCaseAndDeletedFalse(clienteId)
			.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

		List<Cuenta> cuentas = cuentaRepository.findByClienteIdAndDeletedFalse(cliente.getId());
		LocalDateTime inicio = fechaInicio.atStartOfDay();
		LocalDateTime fin = fechaFin.plusDays(1).atStartOfDay().minusNanos(1);
		List<Movimiento> movimientos = movimientoRepository.findReportMovements(cliente.getId(), inicio, fin);
		Map<Long, List<Movimiento>> movimientosByCuenta = movimientos.stream()
			.collect(Collectors.groupingBy(m -> m.getCuenta().getId()));

		BigDecimal totalCreditos = BigDecimal.ZERO;
		BigDecimal totalDebitos = BigDecimal.ZERO;

		List<ReporteCuentaDto> cuentasReporte = cuentas.stream()
			.map(cuenta -> {
				List<Movimiento> movimientosCuenta = movimientosByCuenta.getOrDefault(cuenta.getId(), List.of());
				List<ReporteMovimientoDto> movimientosDto = movimientosCuenta.stream()
					.map(this::toMovimientoDto)
					.toList();

				BigDecimal creditos = movimientosCuenta.stream()
					.map(Movimiento::getValor)
					.filter(v -> v.signum() > 0)
					.reduce(BigDecimal.ZERO, BigDecimal::add);

				BigDecimal debitos = movimientosCuenta.stream()
					.map(Movimiento::getValor)
					.filter(v -> v.signum() < 0)
					.map(BigDecimal::abs)
					.reduce(BigDecimal.ZERO, BigDecimal::add);

				return ReporteCuentaDto.builder()
					.numeroCuenta(cuenta.getNumeroCuenta())
					.tipoCuenta(cuenta.getTipoCuenta())
					.saldoInicial(cuenta.getSaldoInicial())
					.saldoActual(cuenta.getSaldoActual())
					.estado(cuenta.getEstado())
					.movimientos(movimientosDto)
					.totalCreditos(creditos)
					.totalDebitos(debitos)
					.build();
			})
			.toList();

		for (ReporteCuentaDto cuentaReporte : cuentasReporte) {
			totalCreditos = totalCreditos.add(cuentaReporte.getTotalCreditos());
			totalDebitos = totalDebitos.add(cuentaReporte.getTotalDebitos());
		}

		return ReporteEstadoCuentaResponse.builder()
			.clienteId(cliente.getClienteId())
			.clienteNombre(cliente.getNombre())
			.fechaInicio(fechaInicio)
			.fechaFin(fechaFin)
			.cuentas(cuentasReporte)
			.totalCreditos(totalCreditos)
			.totalDebitos(totalDebitos)
			.build();
	}

	private ReporteMovimientoDto toMovimientoDto(Movimiento movimiento) {
		return ReporteMovimientoDto.builder()
			.fecha(movimiento.getFecha())
			.tipoMovimiento(movimiento.getTipoMovimiento())
			.movimiento(movimiento.getValor())
			.saldoDisponible(movimiento.getSaldo())
			.build();
	}
}
