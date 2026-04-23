package com.emorocho.banca_backend.service;

import com.emorocho.banca_backend.dto.common.PageResponse;
import com.emorocho.banca_backend.dto.cuenta.CuentaRequest;
import com.emorocho.banca_backend.dto.cuenta.CuentaResponse;
import com.emorocho.banca_backend.entity.enums.TipoCuenta;

public interface CuentaService {
	CuentaResponse create(CuentaRequest request);

	PageResponse<CuentaResponse> findAll(
		Integer page,
		Integer size,
		String sortBy,
		String sortDirection,
		String numeroCuenta,
		String clienteId,
		TipoCuenta tipoCuenta,
		Boolean estado
	);

	CuentaResponse findById(Long id);

	CuentaResponse update(Long id, CuentaRequest request);

	void delete(Long id);
}
