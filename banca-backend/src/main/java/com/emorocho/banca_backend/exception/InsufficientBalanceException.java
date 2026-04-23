package com.emorocho.banca_backend.exception;

import org.springframework.http.HttpStatus;

public class InsufficientBalanceException extends BusinessException {
	public InsufficientBalanceException() {
		super("Saldo no disponible", HttpStatus.BAD_REQUEST);
	}
}
