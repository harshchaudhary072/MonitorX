package com.monitorx.authservice.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.monitorx.authservice.entity.Role;
import com.monitorx.authservice.entity.RoleType;

public interface RoleRepository extends JpaRepository<Role, Long> {
	Optional<Role> findByName(RoleType name);

}
