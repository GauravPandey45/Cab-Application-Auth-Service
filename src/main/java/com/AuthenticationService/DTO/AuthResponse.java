package com.AuthenticationService.DTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class AuthResponse {
	
	private LoginResponse loginResponse;
	private String statusCode;
	private String status;
	private String message;
	
}
