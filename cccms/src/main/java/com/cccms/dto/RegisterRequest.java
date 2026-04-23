package com.cccms.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    // optional role name e.g. ROLE_USER, ROLE_CLERK, ROLE_MANAGER, ROLE_ADMIN
    private String role;
}
