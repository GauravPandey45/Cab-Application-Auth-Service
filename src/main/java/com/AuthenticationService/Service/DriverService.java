package com.AuthenticationService.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.AuthenticationService.Constants.AppConstants;
import com.AuthenticationService.DTO.DriverSignUpRequest;
import com.AuthenticationService.DTO.DriversAvailable;
import com.AuthenticationService.DTO.FindDriversResponse;
import com.AuthenticationService.DTO.LoginRequest;
import com.AuthenticationService.DTO.LoginResponse;
import com.AuthenticationService.Entity.DriversAuth;
import com.AuthenticationService.Entity.UsersAuth;
import com.AuthenticationService.Repository.DriverRepository;
import com.AuthenticationService.Security.JwtUtil;
import com.AuthenticationService.Security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DriverService {

	@Autowired
	SecurityConfig securityConfig;

	@Autowired
	DriverRepository driverRepository;

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	JwtUtil jwtUtil;

	public String saveDriver(DriverSignUpRequest driverSignUpRequest) {
		log.info("Entering Driver SignUp method");
		String signupResponse = null;
		DriversAuth driver = null;
		if (Objects.nonNull(driverSignUpRequest) && !driverSignUpRequest.getUsername().isEmpty()) {
			ObjectMapper mapper = new ObjectMapper();
			driverSignUpRequest.setPassword(securityConfig.passwordEncoder().encode(driverSignUpRequest.getPassword()));
			driverSignUpRequest.setRole(AppConstants.ROLE_DRIVER);
			driverSignUpRequest.setStatus(AppConstants.DRIVER_AVAILABLE);
			driver = new DriversAuth();
			driver = mapper.convertValue(driverSignUpRequest, DriversAuth.class);
			if (Objects.nonNull(driver)) {
				log.info("Saving driver details in DB");
				driverRepository.save(driver);
				signupResponse = "Success";
			} else {
				signupResponse = "Failed";
			}
		}
		log.info("Exiting Driver SignUp method");
		return signupResponse;
	}

	public LoginResponse authenicateDriver(LoginRequest loginRequest) {
		log.info("Entering driver authenication method");
		String driver = null;
		String token = null;
		Optional<DriversAuth> driversAuth = null;
		Authentication authentication = null;
		LoginResponse loginResponse = new LoginResponse();
		if (Objects.nonNull(loginRequest.getUsername()) && !loginRequest.getUsername().isEmpty()) {
			driversAuth = driverRepository.findByUsername(loginRequest.getUsername());
			if (driversAuth.isPresent() && (Objects.nonNull(driversAuth.get().getUsername())
					|| !driversAuth.get().getUsername().isEmpty())) {
				authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
						loginRequest.getUsername(), loginRequest.getPassword()));
				if (authentication.isAuthenticated() == false) {
					log.error("Authenication failed due to invalid username or password");
					loginResponse.setUser(loginRequest.getUsername());
					loginResponse.setToken(token);
					return loginResponse;
				}
			} else {
				log.info("driver is not registered:", loginRequest.getUsername());
				loginResponse.setUser(driver);
				loginResponse.setToken(token);
				return loginResponse;
			}
			log.info("driver authentication completed successfully");
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			driver = userDetails.getUsername();
			token = jwtUtil.generateToken(userDetails.getUsername());
			log.info("Token generated post authentication for driver");
			loginResponse.setUser(driver);
			loginResponse.setToken(token);
			loginResponse.setRole(driversAuth.get().getRole());
			log.info("Exiting driver authentication method");
		}
		return loginResponse;
	}

	public FindDriversResponse getAvailableDriver() {
		log.info("Entering find available driver method");
		FindDriversResponse findDriversResponse = null;
		List<DriversAuth> availableDrivers = null;
		availableDrivers = driverRepository.findByStatus(AppConstants.DRIVER_AVAILABLE);
		if (availableDrivers != null && !availableDrivers.isEmpty()) {
			log.info("Drivers are availbale:{}", availableDrivers);
			List<DriversAvailable> drivers = availableDrivers.stream().filter(Objects::nonNull).map(driver -> {
				DriversAvailable driversAvailable = new DriversAvailable();
				driversAvailable.setDriverId(driver.getId());
				driversAvailable.setDriverId(driver.getId());
				driversAvailable.setDriverName(driver.getDriverName());
				driversAvailable.setPhone(driver.getPhone());
				driversAvailable.setEmail(driver.getEmail());
				driversAvailable.setLocation(driver.getLocation());
				driversAvailable.setType(driver.getCarDetails().getType());
				driversAvailable.setAcType(driver.getCarDetails().getAcType());
				driversAvailable.setBrand(driver.getCarDetails().getBrand());
				driversAvailable.setModel(driver.getCarDetails().getModel());
				driversAvailable.setRegNo(driver.getCarDetails().getRegNo());
				return driversAvailable;
			}).toList();
			findDriversResponse = new FindDriversResponse();
			log.info("Setting available drivers in findDriversResponse");
			findDriversResponse.setAvailableDrivers(drivers);
		}else {
			log.info("Drivers not availbale at the moment");
		}
		return findDriversResponse;
	}

	public DriversAuth updateDriver(DriversAuth drivers) {
		log.info("Entering Driver update method");
		drivers.setPassword(securityConfig.passwordEncoder().encode(drivers.getPassword()));
		log.info("Exiting Driver update method");
		return driverRepository.save(drivers);
	}

}
