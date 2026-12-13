package com.risencore.risencore_api.service;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.JwtAuthenticationResponseDTO;
import com.risencore.risencore_api.dto.LoginRequestDTO;
import com.risencore.risencore_api.dto.SignUpRequestDTO;
import com.risencore.risencore_api.exception.QuotaExceededException;
import com.risencore.risencore_api.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Set<String> RESERVED_USERNAMES =
            Set.of("demo", "admin", "root", "system", "administrator");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final DemoSeedService demoSeedService;

    @Value("${app.sandbox.inactivity-days:14}")
    private int sandboxInactivityDays = 14;

    @Value("${app.sandbox.max-accounts:500}")
    private long maxSandboxAccounts = 500L;

    @Override
    @Transactional
    public void registerUser(SignUpRequestDTO signUpRequest) {
        String normalizedUsername = signUpRequest.getUsername().trim();
        String lower = normalizedUsername.toLowerCase(Locale.ROOT);
        if (RESERVED_USERNAMES.contains(lower) || lower.startsWith("demo_")) {
            throw new IllegalArgumentException("This username is reserved.");
        }

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("Username is already taken!");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<User> expired =
                userRepository.findByAccountTypeInAndExpiresAtBefore(
                        List.of(AccountType.DEMO, AccountType.SANDBOX), now);
        if (!expired.isEmpty()) {
            userRepository.deleteAll(expired);
        }

        if (userRepository.countByAccountType(AccountType.SANDBOX) >= maxSandboxAccounts) {
            throw new QuotaExceededException(
                    "Sandbox account capacity reached. Please try the instant demo instead.");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setAccountType(AccountType.SANDBOX);
        user.setRoles(Set.of(Role.USER));
        user.setCreatedAt(now);
        user.setLastActiveAt(now);
        user.setExpiresAt(now.plusDays(sandboxInactivityDays));

        userRepository.save(user);
    }

    @Override
    @Transactional
    public JwtAuthenticationResponseDTO loginUser(LoginRequestDTO loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(), loginRequest.getPassword()));

        var user =
                userRepository
                        .findByUsername(loginRequest.getUsername())
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Invalid username or password."));

        if (user.getAccountType() == AccountType.SANDBOX) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            user.setLastActiveAt(now);
            user.setExpiresAt(now.plusDays(sandboxInactivityDays));
            userRepository.save(user);
        }

        var jwt = jwtService.generateToken(user);
        return new JwtAuthenticationResponseDTO(jwt);
    }

    @Override
    @Transactional
    public JwtAuthenticationResponseDTO createDemoSession() {
        User demoUser = demoSeedService.createIsolatedDemoUser();
        String jwt = jwtService.generateToken(demoUser);
        return new JwtAuthenticationResponseDTO(jwt);
    }
}
