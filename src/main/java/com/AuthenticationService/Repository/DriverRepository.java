package com.AuthenticationService.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.AuthenticationService.Entity.DriversAuth;

@Repository
public interface DriverRepository extends JpaRepository<DriversAuth, UUID> {
	
	Optional<DriversAuth> findByUsername(String username);

	List<DriversAuth> findByStatus(String status);

}
