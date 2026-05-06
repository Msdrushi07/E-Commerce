package com.user.exception;

import org.springframework.http.HttpStatus;

import com.user.dtos.UserDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {

	String message;
	HttpStatus status;
}
