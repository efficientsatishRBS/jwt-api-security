package com.main.order.mgmt.controller;

import java.time.Instant;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.main.order.mgmt.dto.AuthRequest;
import com.main.order.mgmt.dto.AuthResponse;
import com.main.order.mgmt.dto.RefreshRequest;
import com.main.order.mgmt.jwt.service.AuthService;
import com.main.order.mgmt.model.UserEntity;
import com.main.order.mgmt.repo.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final UserRepository userRepository;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public AuthController(AuthService authService, UserRepository userRepository) {
		this.authService = authService;
		this.userRepository = userRepository;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody AuthRequest req) {
		Set<String> roles = req.getRoles() == null ? Set.of("ROLE_USER") : req.getRoles();
		UserEntity u = authService.register(req.getUsername(), req.getPassword(), roles);
		return ResponseEntity.ok(u.getUsername());
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody AuthRequest req) {
		UserEntity u = userRepository.findByUsername(req.getUsername()).orElse(null);
		if (u == null || !passwordEncoder.matches(req.getPassword(), u.getPassword())) {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
		String access = authService.createAccessToken(u);
		String refresh = authService.createRefreshToken(u);
		return ResponseEntity.ok(new AuthResponse(access, refresh));
	}

	@PostMapping("/refresh")
	public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest r) {
		return authService.findRefreshToken(r.getRefreshToken()).map(rt -> {
			if (rt.isRevoked() || rt.getExpiryDate().isBefore(Instant.now())) {
				return ResponseEntity.status(401).body("Refresh token invalid/expired");
			}
			UserEntity user = rt.getUser();
			authService.revokeRefreshToken(rt);
			String newRefresh = authService.createRefreshToken(user);
			String newAccess = authService.createAccessToken(user);
			return ResponseEntity.ok(new AuthResponse(newAccess, newRefresh));
		}).orElse(ResponseEntity.status(401).body("Refresh token not found"));
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@Valid @RequestBody RefreshRequest r) {
		return authService.findRefreshToken(r.getRefreshToken()).map(rt -> {
			authService.revokeRefreshToken(rt);
			return ResponseEntity.ok("Logged out");
		}).orElse(ResponseEntity.badRequest().body("Token not found"));
	}
}
