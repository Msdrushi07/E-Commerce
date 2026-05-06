package com.user.exception;

import java.util.HashMap;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;



@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ApiResponse>  employeeAlreadyExistHandler(UserNotFoundException exception){
		ApiResponse apiResponse = new ApiResponse(exception.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apiResponse,HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(UserAlreadyExist.class)
	public ResponseEntity<ApiResponse>  employeeAlreadyExistHandler(UserAlreadyExist exception){
		ApiResponse apiResponse = new ApiResponse(exception.getMessage(),HttpStatus.ALREADY_REPORTED);
		return new ResponseEntity<>(apiResponse,HttpStatus.ALREADY_REPORTED);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Object> MethodargumentexceptionHandler(MethodArgumentNotValidException exception){
		Map<String,String> resp=new HashMap<>();
		exception.getBindingResult().getAllErrors().forEach((a) -> {
			String fieldname= ((FieldError) a).getField();
			String message=a.getDefaultMessage();
			resp.put(fieldname,message);
		});
		return new ResponseEntity<Object>(resp,HttpStatus.BAD_REQUEST);
		
	}

}
