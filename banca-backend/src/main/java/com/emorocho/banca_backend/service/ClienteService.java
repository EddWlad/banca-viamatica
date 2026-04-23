package com.emorocho.banca_backend.service;

import com.emorocho.banca_backend.dto.cliente.ClienteRequest;
import com.emorocho.banca_backend.dto.cliente.ClienteResponse;
import com.emorocho.banca_backend.dto.common.PageResponse;

public interface ClienteService {
	ClienteResponse create(ClienteRequest request);

	PageResponse<ClienteResponse> findAll(
		Integer page,
		Integer size,
		String sortBy,
		String sortDirection,
		String nombre,
		String identificacion,
		Boolean estado
	);

	ClienteResponse findById(Long id);

	ClienteResponse update(Long id, ClienteRequest request);

	void delete(Long id);
}
