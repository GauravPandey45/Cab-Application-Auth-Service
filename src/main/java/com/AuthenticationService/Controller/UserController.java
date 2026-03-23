package com.AuthenticationService.Controller;

import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AuthenticationService.Constants.AppConstants;
import com.AuthenticationService.DTO.ApiResponse;
import com.AuthenticationService.DTO.LoginRequest;
import com.AuthenticationService.DTO.LoginResponse;
import com.AuthenticationService.DTO.SignUpRequest;
import com.AuthenticationService.Entity.UsersAuth;
import com.AuthenticationService.Service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	UserService userService;

	@PostMapping("/signup")
	public ApiResponse addNewUser(@RequestBody String jsonRequest)
			throws JsonMappingException, JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
		SignUpRequest signupRequest = null;
		String signupResponse = null;
		ApiResponse apiResponse = ApiResponse.builder().status(AppConstants.FAILED)
				.statusCode(AppConstants.FAILED_STATUSCODE).message(AppConstants.SIGNUP_FAILED).build();
		signupRequest = new SignUpRequest();
		signupRequest = mapper.readValue(jsonRequest, SignUpRequest.class);
		signupResponse = userService.saveUser(signupRequest);
		if (!signupResponse.isEmpty() && Objects.nonNull(signupResponse)
				&& AppConstants.SUCCESS.equalsIgnoreCase(signupResponse)) {
			apiResponse.setStatus(AppConstants.SUCCESS);
			apiResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
			apiResponse.setMessage(AppConstants.SIGNUP_SUCCESS);
		}
		return apiResponse;
	}

	@PostMapping("/login")
	public ApiResponse validateUser(@RequestBody String jsonRequest) throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		LoginRequest loginRequest = null;
		LoginResponse loginResponse = null;
		ApiResponse apiResponse = ApiResponse.builder().status(AppConstants.FAILED)
				.statusCode(AppConstants.FAILED_STATUSCODE).message(AppConstants.LOGIN_FAILED).build();
		if (!jsonRequest.isEmpty() && Objects.nonNull(jsonRequest)) {
			loginRequest = mapper.readValue(jsonRequest, LoginRequest.class);
		}
		loginResponse = userService.authenicateUser(loginRequest);
		if (Objects.nonNull(loginResponse.getUser()) && Objects.nonNull(loginResponse.getToken())) {
			apiResponse.setResponse(loginResponse);
			apiResponse.setStatus(AppConstants.SUCCESS);
			apiResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
			apiResponse.setMessage(AppConstants.LOGIN_SUCCESS);
		} else if (Objects.nonNull(loginResponse.getUser()) && Objects.isNull(loginResponse.getToken())) {
			apiResponse.setStatusCode(AppConstants.INVALID_CRED_STATUSCODE);
			apiResponse.setMessage(AppConstants.INVALID_CRED_MESSAGE);
		} else {
			apiResponse.setStatusCode(AppConstants.UNREGISTERED_USER_STATUSCODE);
			apiResponse.setMessage(AppConstants.UNREGISTERED_USER_MESSAGE);
		}
		return apiResponse;
	}

	@GetMapping("/profile")
	public ApiResponse getExistingUser(@RequestBody String username) {
		Optional<UsersAuth> user = null;
		ApiResponse apiResponse = ApiResponse.builder().status(AppConstants.FAILED)
				.statusCode(AppConstants.FAILED_STATUSCODE).message(AppConstants.GET_USER_FAILED).build();
		if (!username.isEmpty() && Objects.nonNull(username)) {
			user = userService.getUser(username);
			if (user.isPresent()) {
				apiResponse.setResponse(user);
			}
			apiResponse.setStatus(AppConstants.SUCCESS);
			apiResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
			apiResponse.setMessage(AppConstants.GET_USER_SUCCESS);
		}
		return apiResponse;
	}

	@PutMapping("/update")
	public UsersAuth updatExistingUser(@RequestBody UsersAuth user) {
		return userService.updateUser(user);
	}

}
