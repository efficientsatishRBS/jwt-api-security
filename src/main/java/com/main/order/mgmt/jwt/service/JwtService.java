package com.main.order.mgmt.jwt.service;

import java.security.Key;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${app.jwt.secret}")
	private String jwtSecret;

	@Value("${app.jwt.expiration-ms}")
	private long jwtExpirationMs;

	public String generateAccessToken(String username, Collection<String> roles) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", roles);
		Instant now = Instant.now();
		return Jwts.builder().setClaims(claims).setSubject(username).setIssuedAt(Date.from(now))
				.setExpiration(Date.from(now.plusMillis(jwtExpirationMs)))
				.signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();
	}

	private Key getSigningKey() {
		byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	private Claims getAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
	}

	public String extractUsername(String token) {
		try {
			return getAllClaims(token).getSubject();
		} catch (Exception e) {
			return null;
		}
	}

	public boolean validateToken(String token) {
		try {
			getAllClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

// NEW: extract roles helper
	public List<String> extractRoles(String token) {
		try {
			Claims claims = getAllClaims(token);
			Object roles = claims.get("roles");
			if (roles instanceof List) {
				return ((List<?>) roles).stream().map(Object::toString).collect(Collectors.toList());
			} else if (roles instanceof String) {
				return Arrays.stream(((String) roles).split(",")).map(String::trim).collect(Collectors.toList());
			}
		} catch (Exception ignored) {
		}
		return Collections.emptyList();
	}
}
