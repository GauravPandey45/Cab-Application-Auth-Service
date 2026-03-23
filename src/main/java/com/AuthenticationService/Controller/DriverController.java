package com.AuthenticationService.Controller;

import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AuthenticationService.Constants.AppConstants;
import com.AuthenticationService.DTO.ApiResponse;
import com.AuthenticationService.DTO.DriverSignUpRequest;
import com.AuthenticationService.DTO.FindDriversResponse;
import com.AuthenticationService.DTO.LoginRequest;
import com.AuthenticationService.DTO.LoginResponse;
import com.AuthenticationService.Entity.DriversAuth;
import com.AuthenticationService.Service.DriverService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/driver")
public class DriverController {

	@Autowired
	DriverService driverService;

	@PostMapping("/signup")
	public ApiResponse addNewUser(@RequestBody String jsonRequest) throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		DriverSignUpRequest driverSignupRequest = null;
		String signupResponse = null;
		ApiResponse apiResponse = ApiResponse.builder().status(AppConstants.FAILED)
				.statusCode(AppConstants.FAILED_STATUSCODE).message(AppConstants.DRIVER_SIGNUP_FAILED).build();
		driverSignupRequest = new DriverSignUpRequest();
		driverSignupRequest = mapper.readValue(jsonRequest, DriverSignUpRequest.class);
		signupResponse = driverService.saveDriver(driverSignupRequest);
		if (!signupResponse.isEmpty() && Objects.nonNull(signupResponse)
				&& AppConstants.SUCCESS.equalsIgnoreCase(signupResponse)) {
			apiResponse.setStatus(AppConstants.SUCCESS);
			apiResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
			apiResponse.setMessage(AppConstants.DRIVER_SIGNUP_SUCCESS);
		}
		return apiResponse;
	}

	@PostMapping("/login")
	public ApiResponse validateUser(@RequestBody String jsonRequest) throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		LoginRequest loginRequest = null;
		LoginResponse loginResponse = null;
		ApiResponse apiResponse = ApiResponse.builder().status(AppConstants.FAILED)
				.statusCode(AppConstants.FAILED_STATUSCODE).message(AppConstants.DRIVER_LOGIN_FAILED).build();
		if (!jsonRequest.isEmpty() && Objects.nonNull(jsonRequest)) {
			loginRequest = mapper.readValue(jsonRequest, LoginRequest.class);
		}
		loginResponse = driverService.authenicateDriver(loginRequest);
		if (Objects.nonNull(loginResponse.getUser()) && Objects.nonNull(loginResponse.getToken())) {
			apiResponse.setResponse(loginResponse);
			apiResponse.setStatus(AppConstants.SUCCESS);
			apiResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
			apiResponse.setMessage(AppConstants.DRIVER_LOGIN_SUCCESS);
		} else if (Objects.nonNull(loginResponse.getUser()) && Objects.isNull(loginResponse.getToken())) {
			apiResponse.setStatusCode(AppConstants.INVALID_CRED_STATUSCODE);
			apiResponse.setMessage(AppConstants.INVALID_CRED_MESSAGE);
		} else {
			apiResponse.setStatusCode(AppConstants.UNREGISTERED_USER_STATUSCODE);
			apiResponse.setMessage(AppConstants.UNREGISTERED_USER_MESSAGE);
		}
		return apiResponse;
	}

	@GetMapping("/available")
	public ApiResponse FindAvailableDriver() {
		FindDriversResponse findDriversResponse = null;
		ApiResponse apiResponse = ApiResponse.builder().status(AppConstants.FAILED)
				.statusCode(AppConstants.FAILED_STATUSCODE).message(AppConstants.FIND_DRIVER_FAILED).build();
		findDriversResponse = driverService.getAvailableDriver();
		if (Objects.nonNull(findDriversResponse.getAvailableDrivers()) && !findDriversResponse.getAvailableDrivers().isEmpty()) {
			apiResponse.setResponse(findDriversResponse);
			apiResponse.setStatus(AppConstants.SUCCESS);
			apiResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
			apiResponse.setMessage(AppConstants.FIND_DRIVER_SUCCESS);
		}
		return apiResponse;
	}

	@PutMapping("/update")
	public DriversAuth updatExistingDriver(@RequestBody DriversAuth driver) {
		return driverService.updateDriver(driver);
	}

}
