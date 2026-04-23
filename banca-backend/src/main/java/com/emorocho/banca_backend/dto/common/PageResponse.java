package com.emorocho.banca_backend.dto.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(
	List<T> content,
	int page,
	int size,
	long totalElements,
	int totalPages,
	boolean first,
	boolean last,
	String sortBy,
	String sortDirection
) {
	public static <T> PageResponse<T> from(Page<T> pageResult, String sortBy, String sortDirection) {
		return new PageResponse<>(
			pageResult.getContent(),
			pageResult.getNumber(),
			pageResult.getSize(),
			pageResult.getTotalElements(),
			pageResult.getTotalPages(),
			pageResult.isFirst(),
			pageResult.isLast(),
			sortBy,
			sortDirection
		);
	}
}
