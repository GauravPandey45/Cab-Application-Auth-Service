package com.AuthenticationService.Service;

import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.AuthenticationService.Constants.AppConstants;
import com.AuthenticationService.DTO.LoginRequest;
import com.AuthenticationService.DTO.LoginResponse;
import com.AuthenticationService.DTO.SignUpRequest;
import com.AuthenticationService.Entity.UsersAuth;
import com.AuthenticationService.Repository.UserRepository;
import com.AuthenticationService.Security.JwtUtil;
import com.AuthenticationService.Security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserService {
	
	@Autowired
	UserRepository customersrepository;
	
	@Autowired
	SecurityConfig securityConfig;
	
	@Autowired
	AuthenticationManager authenticationManager;
	
	@Autowired
	JwtUtil jwtUtil;
	
	public String saveUser(SignUpRequest signUpRequest) {
		log.info("Entering user SignUp method");
		String signupResponse = null;
		UsersAuth users = null;
		if(Objects.nonNull(signUpRequest) && !StringUtils.isEmpty(signUpRequest)) {
			ObjectMapper mapper = new ObjectMapper();
			signUpRequest.setPassword(securityConfig.passwordEncoder().encode(signUpRequest.getPassword()));
			signUpRequest.setRole(AppConstants.ROLE_CUSTOMER);
			users = new UsersAuth();
			users = mapper.convertValue(signUpRequest, UsersAuth.class);
			if(Objects.nonNull(users)) {
				log.info("Saving user details in DB");
				customersrepository.save(users);
				signupResponse = "Success";
			}else {
				signupResponse ="Failed";
			}
		}
		log.info("Exiting user SignUp method");
		return signupResponse;
	}
	
	public LoginResponse authenicateUser(LoginRequest loginRequest) {
		log.info("Entering user authenication method");
		String user = null;
		String token = null;
		Optional<UsersAuth> usersAuth = null;
		Authentication authentication = null;
		LoginResponse loginResponse = new LoginResponse();
		if(Objects.nonNull(loginRequest.getUsername()) && !loginRequest.getUsername().isEmpty()) {
			usersAuth =  customersrepository.findByUsername(loginRequest.getUsername());
			if(usersAuth.isPresent() && 
					(Objects.nonNull(usersAuth.get().getUsername()) || !usersAuth.get().getUsername().isEmpty())) {
				authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),loginRequest.getPassword()));
				if (authentication.isAuthenticated()==false) {
					log.error("Authenication failed due to invalid username or password");
					loginResponse.setUser(loginRequest.getUsername());
					loginResponse.setToken(token);
					return loginResponse;
				}
			}else {
				log.info("User is not registered:", loginRequest.getUsername());
				loginResponse.setUser(user);
				loginResponse.setToken(token);
				return loginResponse;
			}
			log.info("User authentication completed successfully");
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			user = userDetails.getUsername();
			token = jwtUtil.generateToken(userDetails.getUsername());
			log.info("Token generated post authentication for user");
			loginResponse.setUser(user);
			loginResponse.setToken(token);
			loginResponse.setRole(usersAuth.get().getRole());
			log.info("Exiting user authentication method");
		}
		return loginResponse;
	}
	
	public Optional<UsersAuth> getUser(String username) {
		log.info("Retrieving Customer profile");
		return customersrepository.findByUsername(username);
	}
	
	public UsersAuth updateUser(UsersAuth users) {
		log.info("Entering Customer update method");
		users.setPassword(securityConfig.passwordEncoder().encode(users.getPassword()));
		log.info("Exiting Customer update method");
		return customersrepository.save(users);
	}

}
