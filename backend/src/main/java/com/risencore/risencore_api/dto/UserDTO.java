package com.risencore.risencore_api.dto;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.Role;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private AccountType accountType;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Set<Role> roles;
}
