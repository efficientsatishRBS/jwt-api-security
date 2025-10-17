package com.main.order.mgmt.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequest {
	@NotBlank
	private String username;
	@NotBlank
	private String password;
	private Set<String> roles; // optional for register
}
