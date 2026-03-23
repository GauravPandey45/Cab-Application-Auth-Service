package com.AuthenticationService.DTO;

import java.util.List;

import com.AuthenticationService.Entity.CarDetails;

import lombok.Data;

@Data
public class DriverSignUpRequest {
	
	private String driverName;
	private String phone;
	private String email;
	private String username;
	private String password;
	private CarDetails carDetails;
	private String address;
	private List<Double> location;
	private String role;
	private String status;

}
