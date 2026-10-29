package com.klef.ms.sdp.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	public void handleResouceNotFound( ResourceNotFoundException ex) {
		Map<String,Object> map = new HashMap<>();
		
	}
}
