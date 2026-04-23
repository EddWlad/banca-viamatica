package com.emorocho.banca_backend.service.impl;

import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.dto.cuenta.CuentaRequest;
import com.emorocho.banca_backend.dto.cuenta.CuentaResponse;
import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.Movimiento;
import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import com.emorocho.banca_backend.exception.BusinessException;
import com.emorocho.banca_backend.exception.DuplicateResourceException;
import com.emorocho.banca_backend.exception.InsufficientBalanceException;
import com.emorocho.banca_backend.exception.ResourceNotFoundException;
import com.emorocho.banca_backend.mapper.CuentaMapper;
import com.emorocho.banca_backend.repository.ClienteRepository;
import com.emorocho.banca_backend.repository.CuentaRepository;
import com.emorocho.banca_backend.repository.MovimientoRepository;
import com.emorocho.banca_backend.service.CuentaService;
import com.emorocho.banca_backend.specification.CuentaSpecification;
import com.emorocho.banca_backend.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {

	private final CuentaRepository cuentaRepository;
	private final ClienteRepository clienteRepository;
	private final MovimientoRepository movimientoRepository;
	private final CuentaMapper cuentaMapper;

	@Override
	@Transactional
	public CuentaResponse create(CuentaRequest request) {
		validateCuentaUnique(request.getNumeroCuenta(), null);
		Cliente cliente = findActiveClienteByClienteId(request.getClienteId());
		if (!Boolean.TRUE.equals(cliente.getEstado())) {
			throw new BusinessException("No se puede crear cuenta para un cliente inactivo");
		}
		Cuenta cuenta = cuentaMapper.toEntity(request, cliente);
		cuenta.setSaldoActual(request.getSaldoInicial());
		Cuenta saved = cuentaRepository.save(cuenta);
		return cuentaMapper.toResponse(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public PageResponse<CuentaResponse> findAll(
		Integer page,
		Integer size,
		String sortBy,
		String sortDirection,
		String numeroCuenta,
		String clienteId,
		TipoCuenta tipoCuenta,
		Boolean estado
	) {
		Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDirection);
		Page<CuentaResponse> result = cuentaRepository.findAll(
				CuentaSpecification.withFilters(numeroCuenta, clienteId, tipoCuenta, estado),
				pageable
			)
			.map(cuentaMapper::toResponse);
		return PageResponse.from(result, sortBy, sortDirection);
	}

	@Override
	@Transactional(readOnly = true)
	public CuentaResponse findById(Long id) {
		return cuentaMapper.toResponse(findActiveCuentaById(id));
	}

	@Override
	@Transactional
	public CuentaResponse update(Long id, CuentaRequest request) {
		Cuenta cuenta = findActiveCuentaById(id);
		validateCuentaUnique(request.getNumeroCuenta(), id);
		Cliente cliente = findActiveClienteByClienteId(request.getClienteId());
		cuentaMapper.applyToEntity(request, cuenta, cliente);
		recalculateAccountBalance(cuenta);
		Cuenta updated = cuentaRepository.save(cuenta);
		return cuentaMapper.toResponse(updated);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Cuenta cuenta = findActiveCuentaById(id);
		cuenta.setDeleted(true);
		cuenta.setEstado(false);
		cuentaRepository.save(cuenta);
	}

	private void recalculateAccountBalance(Cuenta cuenta) {
		List<Movimiento> movimientos = movimientoRepository.findByCuentaIdAndDeletedFalseOrderByFechaAscIdAsc(cuenta.getId());
		BigDecimal saldo = cuenta.getSaldoInicial();

		for (Movimiento movimiento : movimientos.stream()
			.sorted(Comparator.comparing(Movimiento::getFecha).thenComparing(Movimiento::getId))
			.toList()) {
			BigDecimal valor = normalizeSignedValue(movimiento.getValor(), movimiento.getTipoMovimiento().name());
			if (valor.signum() < 0 && saldo.add(valor).signum() < 0) {
				throw new InsufficientBalanceException();
			}
			saldo = saldo.add(valor);
			movimiento.setValor(valor);
			movimiento.setSaldo(saldo);
		}

		cuenta.setSaldoActual(saldo);
		movimientoRepository.saveAll(movimientos);
	}

	private BigDecimal normalizeSignedValue(BigDecimal value, String tipoMovimiento) {
		BigDecimal abs = value.abs();
		return "DEBITO".equals(tipoMovimiento) ? abs.negate() : abs;
	}

	private void validateCuentaUnique(String numeroCuenta, Long currentId) {
		boolean exists = currentId == null
			? cuentaRepository.existsByNumeroCuentaAndDeletedFalse(numeroCuenta)
			: cuentaRepository.existsByNumeroCuentaAndDeletedFalseAndIdNot(numeroCuenta, currentId);
		if (exists) {
			throw new DuplicateResourceException("Ya existe una cuenta con el numero de cuenta proporcionado");
		}
	}

	private Cliente findActiveClienteByClienteId(String clienteId) {
		return clienteRepository.findByClienteIdIgnoreCaseAndDeletedFalse(clienteId)
			.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
	}

	private Cuenta findActiveCuentaById(Long id) {
		return cuentaRepository.findByIdAndDeletedFalse(id)
			.orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada"));
	}
}
