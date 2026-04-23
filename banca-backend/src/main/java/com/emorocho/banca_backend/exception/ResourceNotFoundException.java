package com.emorocho.banca_backend.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {
	public ResourceNotFoundException(String message) {
		super(message, HttpStatus.NOT_FOUND);
	}
}
