package com.emorocho.banca_backend.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationUtils {

	private static final int DEFAULT_PAGE = 0;
	private static final int DEFAULT_SIZE = 10;
	private static final int MAX_SIZE = 100;

	private PaginationUtils() {
	}

	public static Pageable buildPageable(Integer page, Integer size, String sortBy, String sortDirection) {
		int safePage = page == null || page < 0 ? DEFAULT_PAGE : page;
		int safeSize = size == null || size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
		String safeSortBy = sortBy == null || sortBy.isBlank() ? "id" : sortBy;
		Sort.Direction direction = Sort.Direction.fromOptionalString(sortDirection).orElse(Sort.Direction.ASC);
		return PageRequest.of(safePage, safeSize, Sort.by(direction, safeSortBy));
	}
}
