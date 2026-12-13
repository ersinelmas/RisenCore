package com.risencore.risencore_api;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createAdminUser();
        createTestUser();
    }

    private void createAdminUser() {
        if (userRepository.findByUsername("adminuser").isEmpty()) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            User admin = new User();
            admin.setUsername("adminuser");
            admin.setPassword(passwordEncoder.encode("adminpass123"));
            admin.setAccountType(AccountType.ADMIN);
            admin.setCreatedAt(now);
            admin.setLastActiveAt(now);
            admin.setRoles(Set.of(Role.ADMIN, Role.USER));
            userRepository.save(admin);
            System.out.println(">>> Created ADMIN user");
        }
    }

    private void createTestUser() {
        if (userRepository.findByUsername("testuser").isEmpty()) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            User user = new User();
            user.setUsername("testuser");
            user.setPassword(passwordEncoder.encode("userpass123"));
            user.setAccountType(AccountType.SANDBOX);
            user.setCreatedAt(now);
            user.setLastActiveAt(now);
            user.setExpiresAt(now.plusDays(14));
            user.setRoles(Set.of(Role.USER));
            userRepository.save(user);
            System.out.println(">>> Created TEST user");
        }
    }
}
