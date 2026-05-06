package com.user.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.user.dtos.UserDto;
import com.user.dtos.UserRequest;
import com.user.entity.User;
import com.user.exception.UserAlreadyExist;
import com.user.exception.UserNotFoundException;
import com.user.jwt.jwtService;
import com.user.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private jwtService jjwtService;
	
	
	@Autowired
    private PasswordEncoder passwordEncoder;
	
	@PostMapping("/signup")
	public ResponseEntity<String> signup(@RequestBody UserDto userDto) throws UserAlreadyExist{
		String response = userService.signup(userDto);
		return new ResponseEntity<>(response,HttpStatus.OK);
	}
	
	@PostMapping("/login")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<String> login(@RequestBody UserRequest userRequest) throws UserNotFoundException{
		String response = userService.login(userRequest);
		return new ResponseEntity<>(response,HttpStatus.OK);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/get")
	public ResponseEntity<List<User>> getAllUser(){
		List<User> response = userService.getAllUser();
		return new ResponseEntity<>(response,HttpStatus.OK);
	}
	
	 @PostMapping("/token")
	    public String getToken(@RequestBody UserRequest userRequest) {
	       
	            return jjwtService.generateToken(userRequest.getEmail());
	        } 
	    
	
}
