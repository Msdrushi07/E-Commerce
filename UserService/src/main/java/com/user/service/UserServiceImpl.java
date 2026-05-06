package com.user.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.user.dtos.UserDto;
import com.user.dtos.UserRequest;
import com.user.entity.User;
import com.user.exception.UserAlreadyExist;
import com.user.exception.UserNotFoundException;
import com.user.jwt.jwtService;
import com.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final ModelMapper modelMapper;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final jwtService  jwtService;

    @Override
    public String signup(UserDto userDto) throws UserAlreadyExist {

        User user = modelMapper.map(userDto, User.class);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        try {
            userRepo.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new UserAlreadyExist("User already exists");
            // at DB Level add unique constraint 
            // ALTER TABLE users ADD CONSTRAINT uk_user_id UNIQUE (user_id);
            // ADD CONSTRAINT uk_email UNIQUE (email);
        }

        return "User registered successfully";
    }

    @Override
    public String login(UserRequest userRequest) {

        User user = userRepo.findByEmail(userRequest.getEmail());

        if (user == null ||
            !passwordEncoder.matches(userRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

     return "logged in successfully";
    }

    @Override
	public List<User> getAllUser() {
		return userRepo.findAll();
	}
    
//    @Override
//    public LoginResponse login(UserRequest userRequest) {
//
//        User user = userRepo.findByEmail(userRequest.getEmail());
//
//        if (user == null ||
//            !passwordEncoder.matches(userRequest.getPassword(), user.getPassword())) {
//            throw new RuntimeException("Invalid credentials");
//        }
//
//        String token = jwtService.generateToken(user);
//
//        return new LoginResponse(token, "Login successful");
//    }

}


