package com.user.service;

import java.util.List;

import com.user.dtos.UserDto;
import com.user.dtos.UserRequest;
import com.user.entity.User;
import com.user.exception.UserAlreadyExist;
import com.user.exception.UserNotFoundException;

public interface UserService {
	
	String signup(UserDto userDSto) throws UserAlreadyExist;
	String login(UserRequest userRequest) throws UserNotFoundException;
	List<User> getAllUser();
	

}
