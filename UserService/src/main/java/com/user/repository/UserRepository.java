package com.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.user.entity.User;

public interface UserRepository extends JpaRepository<User,Integer>{
	
	User findByUserId(int userId);
	User findByEmailAndPassword(String email,String password);
	User findByEmail(String email);

}
