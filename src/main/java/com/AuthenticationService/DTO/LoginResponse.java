package com.AuthenticationService.DTO;

import lombok.Data;

@Data
public class LoginResponse {
	
	private Object user;
	private String token;
	private String role;

}
