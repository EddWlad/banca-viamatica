package com.emorocho.banca_backend.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends BusinessException {
	public DuplicateResourceException(String message) {
		super(message, HttpStatus.CONFLICT);
	}
}
