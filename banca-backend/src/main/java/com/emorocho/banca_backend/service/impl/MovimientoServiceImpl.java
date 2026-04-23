package com.emorocho.banca_backend.service.impl;

import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoRequest;
import com.emorocho.banca_backend.dto.movimiento.MovimientoResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoUpdateRequest;
import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.Movimiento;
import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import com.emorocho.banca_backend.exception.BusinessException;
import com.emorocho.banca_backend.exception.DailyWithdrawalLimitExceededException;
import com.emorocho.banca_backend.exception.InsufficientBalanceException;
import com.emorocho.banca_backend.exception.ResourceNotFoundException;
import com.emorocho.banca_backend.mapper.MovimientoMapper;
import com.emorocho.banca_backend.repository.CuentaRepository;
import com.emorocho.banca_backend.repository.MovimientoRepository;
import com.emorocho.banca_backend.service.MovimientoService;
import com.emorocho.banca_backend.specification.MovimientoSpecification;
import com.emorocho.banca_backend.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

	private final MovimientoRepository movimientoRepository;
	private final CuentaRepository cuentaRepository;
	private final MovimientoMapper movimientoMapper;

	@Value("${app.daily-withdrawal-limit:1000.00}")
	private BigDecimal dailyWithdrawalLimit;

	@Override
	@Transactional
	public MovimientoResponse create(MovimientoRequest request) {
		Cuenta cuenta = findActiveCuentaByNumeroCuenta(request.getNumeroCuenta());
		validateCuentaAndClienteStatus(cuenta);

		LocalDateTime fecha = request.getFecha() != null ? request.getFecha() : LocalDateTime.now();
		BigDecimal signedAmount = getSignedAmount(request.getTipoMovimiento(), request.getValor());

		validateDailyWithdrawalLimit(cuenta.getCliente(), signedAmount, fecha.toLocalDate(), null);

		Movimiento movimiento = movimientoMapper.toEntity(request, cuenta, signedAmount, fecha);
		List<Movimiento> ledger = new ArrayList<>(movimientoRepository.findByCuentaIdAndDeletedFalseOrderByFechaAscIdAsc(cuenta.getId()));
		ledger.add(movimiento);

		recalculateLedger(cuenta, ledger);
		movimientoRepository.saveAll(ledger);
		cuentaRepository.save(cuenta);

		return movimientoMapper.toResponse(movimiento);
	}

	@Override
	@Transactional(readOnly = true)
	public PageResponse<MovimientoResponse> findAll(
		Integer page,
		Integer size,
		String sortBy,
		String sortDirection,
		String numeroCuenta,
		TipoMovimiento tipoMovimiento,
		LocalDate fechaDesde,
		LocalDate fechaHasta
	) {
		Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDirection);
		Page<MovimientoResponse> result = movimientoRepository.findAll(
				MovimientoSpecification.withFilters(numeroCuenta, tipoMovimiento, fechaDesde, fechaHasta),
				pageable
			)
			.map(movimientoMapper::toResponse);
		return PageResponse.from(result, sortBy, sortDirection);
	}

	@Override
	@Transactional(readOnly = true)
	public MovimientoResponse findById(Long id) {
		return movimientoMapper.toResponse(findActiveById(id));
	}

	@Override
	@Transactional
	public MovimientoResponse update(Long id, MovimientoUpdateRequest request) {
		Movimiento movimiento = findActiveById(id);
		Cuenta cuenta = movimiento.getCuenta();
		validateCuentaAndClienteStatus(cuenta);

		LocalDateTime fecha = request.getFecha() != null ? request.getFecha() : movimiento.getFecha();
		BigDecimal signedAmount = getSignedAmount(request.getTipoMovimiento(), request.getValor());
		validateDailyWithdrawalLimit(cuenta.getCliente(), signedAmount, fecha.toLocalDate(), id);

		movimientoMapper.applyToEntity(request, movimiento, signedAmount, fecha);
		List<Movimiento> ledger = new ArrayList<>(movimientoRepository.findByCuentaIdAndDeletedFalseOrderByFechaAscIdAsc(cuenta.getId()));

		recalculateLedger(cuenta, ledger);
		movimientoRepository.saveAll(ledger);
		cuentaRepository.save(cuenta);

		return movimientoMapper.toResponse(movimiento);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Movimiento movimiento = findActiveById(id);
		Cuenta cuenta = movimiento.getCuenta();
		movimiento.setDeleted(true);
		movimiento.setEstado(false);
		movimientoRepository.save(movimiento);

		List<Movimiento> ledger = movimientoRepository.findByCuentaIdAndDeletedFalseOrderByFechaAscIdAsc(cuenta.getId());
		recalculateLedger(cuenta, ledger);
		cuentaRepository.save(cuenta);
		if (!ledger.isEmpty()) {
			movimientoRepository.saveAll(ledger);
		}
	}

	private void validateCuentaAndClienteStatus(Cuenta cuenta) {
		if (!Boolean.TRUE.equals(cuenta.getEstado()) || !Boolean.TRUE.equals(cuenta.getCliente().getEstado())) {
			throw new BusinessException("No se puede operar con cuentas o clientes inactivos");
		}
	}

	private void validateDailyWithdrawalLimit(Cliente cliente, BigDecimal signedAmount, LocalDate date, Long excludeId) {
		if (signedAmount.signum() >= 0) {
			return;
		}
		LocalDateTime start = date.atStartOfDay();
		LocalDateTime end = date.plusDays(1).atStartOfDay();
		BigDecimal alreadyWithdrawn = movimientoRepository.getDailyWithdrawalTotalByCliente(
			cliente.getId(),
			start,
			end,
			excludeId
		);
		BigDecimal updatedTotal = alreadyWithdrawn.add(signedAmount.abs());
		if (updatedTotal.compareTo(dailyWithdrawalLimit) > 0) {
			throw new DailyWithdrawalLimitExceededException();
		}
	}

	private void recalculateLedger(Cuenta cuenta, List<Movimiento> ledger) {
		BigDecimal saldo = cuenta.getSaldoInicial();
		List<Movimiento> ordered = ledger.stream()
			.sorted(Comparator.comparing(Movimiento::getFecha).thenComparing(m -> m.getId() == null ? Long.MAX_VALUE : m.getId()))
			.toList();

		for (Movimiento movimiento : ordered) {
			BigDecimal signed = getSignedAmount(movimiento.getTipoMovimiento(), movimiento.getValor().abs());
			if (signed.signum() < 0 && saldo.add(signed).signum() < 0) {
				throw new InsufficientBalanceException();
			}
			saldo = saldo.add(signed);
			movimiento.setValor(signed);
			movimiento.setSaldo(saldo);
		}

		cuenta.setSaldoActual(saldo);
	}

	private BigDecimal getSignedAmount(TipoMovimiento tipoMovimiento, BigDecimal value) {
		BigDecimal absolute = value.abs();
		return tipoMovimiento == TipoMovimiento.DEBITO ? absolute.negate() : absolute;
	}

	private Cuenta findActiveCuentaByNumeroCuenta(String numeroCuenta) {
		return cuentaRepository.findByNumeroCuentaAndDeletedFalse(numeroCuenta)
			.orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada"));
	}

	private Movimiento findActiveById(Long id) {
		return movimientoRepository.findByIdAndDeletedFalse(id)
			.orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado"));
	}
}
