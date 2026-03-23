package com.AuthenticationService.DTO;

import lombok.Data;

@Data
public class SignUpRequest {
	
	private String name;
	private String phone;
	private String email;
	private String username;
	private String password;
	private String role;

}
