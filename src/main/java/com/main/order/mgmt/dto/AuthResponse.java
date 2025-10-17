package com.main.order.mgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    public AuthResponse(String access, String refresh) {
		
          this.accessToken = access;
          this.refreshToken = refresh;
	}
	private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
}
