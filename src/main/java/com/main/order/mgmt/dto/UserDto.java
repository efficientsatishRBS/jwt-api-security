package com.main.order.mgmt.dto;

import java.util.Set;

import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String username;
    private Set<String> roles;
}
