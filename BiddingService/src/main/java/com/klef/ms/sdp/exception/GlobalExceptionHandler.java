package com.klef.ms.sdp.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(AmountExceededException.class)
	public ResponseEntity<String> handleAmount(AmountExceededException e ) {
		return ResponseEntity.status(400).body(e.getMessage());
	}
	
}
