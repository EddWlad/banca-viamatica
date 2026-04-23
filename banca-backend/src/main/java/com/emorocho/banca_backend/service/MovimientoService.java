package com.emorocho.banca_backend.service;

import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoRequest;
import com.emorocho.banca_backend.dto.movimiento.MovimientoResponse;
import com.emorocho.banca_backend.dto.movimiento.MovimientoUpdateRequest;
import com.emorocho.banca_backend.entity.enums.TipoMovimiento;

import java.time.LocalDate;

public interface MovimientoService {
	MovimientoResponse create(MovimientoRequest request);

	PageResponse<MovimientoResponse> findAll(
		Integer page,
		Integer size,
		String sortBy,
		String sortDirection,
		String numeroCuenta,
		TipoMovimiento tipoMovimiento,
		LocalDate fechaDesde,
		LocalDate fechaHasta
	);

	MovimientoResponse findById(Long id);

	MovimientoResponse update(Long id, MovimientoUpdateRequest request);

	void delete(Long id);
}
