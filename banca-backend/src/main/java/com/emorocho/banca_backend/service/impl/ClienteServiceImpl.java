package com.emorocho.banca_backend.service.impl;

import com.emorocho.banca_backend.dto.cliente.ClienteRequest;
import com.emorocho.banca_backend.dto.cliente.ClienteResponse;
import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.exception.BusinessException;
import com.emorocho.banca_backend.exception.DuplicateResourceException;
import com.emorocho.banca_backend.exception.ResourceNotFoundException;
import com.emorocho.banca_backend.mapper.ClienteMapper;
import com.emorocho.banca_backend.repository.ClienteRepository;
import com.emorocho.banca_backend.repository.CuentaRepository;
import com.emorocho.banca_backend.service.ClienteService;
import com.emorocho.banca_backend.specification.ClienteSpecification;
import com.emorocho.banca_backend.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

	private static final Pattern CLIENTE_ID_SUFFIX_PATTERN = Pattern.compile("(\\d+)$");

	private final ClienteRepository clienteRepository;
	private final CuentaRepository cuentaRepository;
	private final ClienteMapper clienteMapper;

	@Override
	@Transactional
	public ClienteResponse create(ClienteRequest request) {
		request.setClienteId(generateClienteId());
		validateUniqueFields(request, null);
		Cliente cliente = clienteMapper.toEntity(request);
		Cliente saved = clienteRepository.save(cliente);
		return clienteMapper.toResponse(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public PageResponse<ClienteResponse> findAll(
		Integer page,
		Integer size,
		String sortBy,
		String sortDirection,
		String nombre,
		String identificacion,
		Boolean estado
	) {
		Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDirection);
		Page<ClienteResponse> result = clienteRepository.findAll(
				ClienteSpecification.withFilters(nombre, identificacion, estado),
				pageable
			)
			.map(clienteMapper::toResponse);
		return PageResponse.from(result, sortBy, sortDirection);
	}

	@Override
	@Transactional(readOnly = true)
	public ClienteResponse findById(Long id) {
		Cliente cliente = findActiveById(id);
		return clienteMapper.toResponse(cliente);
	}

	@Override
	@Transactional
	public ClienteResponse update(Long id, ClienteRequest request) {
		Cliente cliente = findActiveById(id);
		request.setClienteId(cliente.getClienteId());
		validateUniqueFields(request, id);
		clienteMapper.applyToEntity(request, cliente);
		Cliente updated = clienteRepository.save(cliente);
		return clienteMapper.toResponse(updated);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Cliente cliente = findActiveById(id);
		if (cuentaRepository.existsByClienteIdAndDeletedFalse(id)) {
			throw new BusinessException("No se puede eliminar el cliente porque tiene cuentas activas asociadas");
		}
		cliente.setDeleted(true);
		cliente.setEstado(false);
		clienteRepository.save(cliente);
	}

	private void validateUniqueFields(ClienteRequest request, Long currentId) {
		boolean identificacionExists = currentId == null
			? clienteRepository.existsByIdentificacionAndDeletedFalse(request.getIdentificacion())
			: clienteRepository.existsByIdentificacionAndDeletedFalseAndIdNot(request.getIdentificacion(), currentId);

		if (identificacionExists) {
			throw new DuplicateResourceException("Ya existe un cliente con la identificacion proporcionada");
		}

		if (StringUtils.hasText(request.getClienteId())) {
			boolean clienteIdExists = currentId == null
				? clienteRepository.existsByClienteIdIgnoreCaseAndDeletedFalse(request.getClienteId())
				: clienteRepository.existsByClienteIdIgnoreCaseAndDeletedFalseAndIdNot(request.getClienteId(), currentId);

			if (clienteIdExists) {
				throw new DuplicateResourceException("Ya existe un cliente con el clienteId proporcionado");
			}
		}
	}

	private Cliente findActiveById(Long id) {
		return clienteRepository.findByIdAndDeletedFalse(id)
			.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
	}

	private String generateClienteId() {
		long nextValue = clienteRepository.findAllClienteIds()
			.stream()
			.mapToLong(this::extractClienteSequence)
			.max()
			.orElse(0L) + 1L;

		return "CLI-%04d".formatted(nextValue);
	}

	private long extractClienteSequence(String clienteId) {
		if (!StringUtils.hasText(clienteId)) {
			return 0L;
		}
		Matcher matcher = CLIENTE_ID_SUFFIX_PATTERN.matcher(clienteId.trim());
		if (!matcher.find()) {
			return 0L;
		}
		try {
			return Long.parseLong(matcher.group(1));
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}
}
