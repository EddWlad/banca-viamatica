package com.emorocho.banca_backend.exception;

import com.emorocho.banca_backend.dto.common.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationExceptions(
		MethodArgumentNotValidException ex,
		HttpServletRequest request
	) {
		Map<String, String> details = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			details.put(error.getField(), error.getDefaultMessage());
		}

		return buildErrorResponse(
			HttpStatus.BAD_REQUEST,
			"Error de validacion",
			request.getRequestURI(),
			details
		);
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, HttpServletRequest request) {
		return buildErrorResponse(
			ex.getStatus(),
			ex.getMessage(),
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
		DataIntegrityViolationException ex,
		HttpServletRequest request
	) {
		return buildErrorResponse(
			HttpStatus.CONFLICT,
			"Conflicto de integridad de datos",
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleMessageNotReadable(
		HttpMessageNotReadableException ex,
		HttpServletRequest request
	) {
		return buildErrorResponse(
			HttpStatus.BAD_REQUEST,
			"El cuerpo de la solicitud es invalido",
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
		return buildErrorResponse(
			HttpStatus.INTERNAL_SERVER_ERROR,
			"Ocurrio un error interno en el servidor",
			request.getRequestURI(),
			null
		);
	}

	private ResponseEntity<ErrorResponse> buildErrorResponse(
		HttpStatus status,
		String message,
		String path,
		Map<String, String> details
	) {
		ErrorResponse errorResponse = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			status.getReasonPhrase(),
			message,
			path,
			details
		);
		return ResponseEntity.status(status).body(errorResponse);
	}
}
