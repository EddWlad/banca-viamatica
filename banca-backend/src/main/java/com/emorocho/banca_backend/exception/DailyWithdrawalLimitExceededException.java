package com.emorocho.banca_backend.exception;

import org.springframework.http.HttpStatus;

public class DailyWithdrawalLimitExceededException extends BusinessException {
	public DailyWithdrawalLimitExceededException() {
		super("Cupo diario excedido", HttpStatus.BAD_REQUEST);
	}
}
