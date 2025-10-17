package com.main.order.mgmt.controller;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.main.order.mgmt.dto.UserResponse;
import com.main.order.mgmt.model.UserEntity;
import com.main.order.mgmt.repo.UserRepository;

@RestController
@RequestMapping("/api/user")
public class UserController {

	private final UserRepository userRepository;

	public UserController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping("/me")
	@PreAuthorize("hasAnyRole('USER','ADMIN')")
	public UserResponse me(Authentication auth) {
		UserEntity userEntity = userRepository.findByUsername(auth.getName()).orElseThrow();

		Set<String> roles = userEntity.getRoles().stream().map(t -> t.getRoleName()).collect(Collectors.toSet());

		return new UserResponse(userEntity.getId(), userEntity.getUsername(), userEntity.isEnabled(),
				userEntity.getCreatedAt(), roles);

	}
}
