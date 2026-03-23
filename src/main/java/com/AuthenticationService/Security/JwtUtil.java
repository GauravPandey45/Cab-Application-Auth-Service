package com.AuthenticationService.Security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.AuthenticationService.Entity.DriversAuth;
import com.AuthenticationService.Entity.UsersAuth;
import com.AuthenticationService.Repository.DriverRepository;
import com.AuthenticationService.Repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtUtil {
	
	@Value("${jwt.secret.key}")
	private String secretKey;
	
	@Value("${expiration.min}")
	private long expirationMin;
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	DriverRepository driverRepository;
	
	
	public SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(secretKey.getBytes());
	}
	
	public String generateToken(String username) {
		Map<String, Object> claims = new HashMap<>();
		Optional<UsersAuth> user = null;
		Optional<DriversAuth> driver = null;
		log.info("Finding username in DB for token generation:{}", username);
		if(!username.isEmpty() && Objects.nonNull(username)) {
			log.info("Finding username in user repository");
			user =  userRepository.findByUsername(username);
			if (Objects.isNull(user) || user.isEmpty()) {
				log.info("Finding username in driver repository");
				driver =  driverRepository.findByUsername(username);
				if(Objects.isNull(driver) || driver.isEmpty()) {	
					log.info("Username not found in DB");
						throw new UsernameNotFoundException("User not found: "+username);
				}
			}
			claims.put("username",username);
			if (Objects.nonNull(user) && !user.isEmpty()) {
				claims.put("name", user.get().getName());
				claims.put("email", user.get().getEmail());
				claims.put("phone", user.get().getPhone());
				claims.put("role", user.get().getRole());
				
			}else {
				claims.put("name", driver.get().getDriverName());
				claims.put("email", driver.get().getEmail());
				claims.put("phone", driver.get().getPhone());
				claims.put("role", driver.get().getRole());
			}
		}
		return Jwts.builder()
					.claims(claims)
					.subject(username)
					.header().empty().add("typ", "JWT")
					.and()
					.issuedAt(new Date(System.currentTimeMillis()))
					.expiration(new Date(System.currentTimeMillis()+expirationMin))
					.signWith(getSecretKey())
					.compact();
		
	}
	
	public boolean validateToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	public Claims extractAllClaims(String token) {
		return Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();
	}
	
	public <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
		final Claims claims = extractAllClaims(token);
		return claimResolver.apply(claims);
	}
	
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}
	
	public Date extractExpiration (String token) {
		return extractClaim(token, Claims::getExpiration);
	}
	
	public boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	
}
