package com.user.config;

import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.user.filter.HeaderAuthFilter;

import jakarta.servlet.Filter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
	

	@Autowired
	private HeaderAuthFilter filter;
	
	@Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

	 @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	        http
	            // Disable CSRF
	            .csrf(csrf -> csrf.disable())

	            // Make it stateless (no HTTP session)
	            .sessionManagement(session -> 
	                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	            )

	            // Allow all requests
	            .authorizeHttpRequests(auth -> auth
	                    .requestMatchers("/user/token").permitAll()
	                    .anyRequest().authenticated()
	                ).addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);

	        return http.build();
	    }
	 // when we expect the token from OAuth server will use below bean to validate the token
//	  @Bean
//	 public JwtDecoder jwtDecoder() {
//	     SecretKey key = new SecretKeySpec(
//	         SECRET.getBytes(StandardCharsets.UTF_8),
//	         "HmacSHA256"
//	     );
//
//	     return NimbusJwtDecoder.withSecretKey(key).build();
//	 }

	

}