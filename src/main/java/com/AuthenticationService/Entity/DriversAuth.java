package com.AuthenticationService.Entity;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Drivers")
public class DriversAuth {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@JsonIgnore
	private UUID Id;
	
	@Column(nullable = false)
	private String driverName;
	
	@Column(nullable = false)
	private String phone;
	
	@Column(nullable = false)
	private String email;
	
	@Column(nullable = false)
	private String username;
	
	@Column(nullable = false)
	private String password;
	
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "cardId")
	private CarDetails carDetails;
	
	@Column(nullable = false)
	private String address;
	
	@Column(nullable = false)
	private List<Double> location;
	
	@Column(nullable = false)
	private String role;
	
	@Column(nullable = false)
	private String status;

}
