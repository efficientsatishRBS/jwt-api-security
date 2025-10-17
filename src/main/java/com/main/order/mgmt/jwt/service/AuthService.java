package com.main.order.mgmt.jwt.service;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.main.order.mgmt.model.RefreshToken;
import com.main.order.mgmt.model.Role;
import com.main.order.mgmt.model.UserEntity;
import com.main.order.mgmt.repo.RefreshTokenRepository;
import com.main.order.mgmt.repo.RoleRepository;
import com.main.order.mgmt.repo.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final JwtService jwtService;
	private final long refreshTokenExpirationMs;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
			JwtService jwtService, @Value("${app.jwt.refresh-expiration-ms}") long refreshTokenExpirationMs,
			RoleRepository roleRepository) {
		this.userRepository = userRepository;
		this.refreshTokenRepository = refreshTokenRepository;
		this.jwtService = jwtService;
		this.refreshTokenExpirationMs = refreshTokenExpirationMs;
		this.roleRepository = roleRepository;
	}

	public UserEntity register(String username, String rawPassword, Set<String> roleNames) {
		// Check if username already exists
		if (userRepository.findByUsername(username).isPresent()) {
			throw new IllegalArgumentException("Username already exists");
		}

		// Fetch roles from RoleRepository
		Set<Role> roles = roleNames.stream()
				.map(role -> roleRepository.findByRoleName(role)
						.orElseThrow(() -> new IllegalArgumentException("Role not found: " + role)))
				.collect(Collectors.toSet());

		// Create new user
		UserEntity user = UserEntity.builder().username(username).password(passwordEncoder.encode(rawPassword))
				.enabled(true).roles(roles).build();

		// Save and return
		return userRepository.save(user);
	}

	public String createAccessToken(UserEntity user) {
		Set<String> roles = user.getRoles().stream().map(r -> r.getRoleName()).collect(Collectors.toSet());
		return jwtService.generateAccessToken(user.getUsername(), roles);
	}

	public String createRefreshToken(UserEntity user) {
		String token = UUID.randomUUID().toString() + "." + UUID.randomUUID().toString();
		RefreshToken rt = RefreshToken.builder().token(token).user(user)
				.expiryDate(Instant.now().plusMillis(refreshTokenExpirationMs)).revoked(false).build();
		RefreshToken saved = refreshTokenRepository.save(rt);
		return saved.getToken();
	}

	public Optional<RefreshToken> findRefreshToken(String token) {
		return refreshTokenRepository.findByToken(token);
	}

	public void revokeRefreshToken(RefreshToken rt) {
		rt.setRevoked(true);
		refreshTokenRepository.save(rt);
	}

	public void revokeAll(UserEntity user) {
		refreshTokenRepository.deleteAllByUser(user);
	}
}
