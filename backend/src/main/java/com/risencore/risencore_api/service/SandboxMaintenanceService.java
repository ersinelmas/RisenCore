package com.risencore.risencore_api.service;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SandboxMaintenanceService {

    private final UserRepository userRepository;

    @Scheduled(cron = "${app.sandbox.cleanup-cron:0 15 * * * *}")
    @Transactional
    public int cleanupExpiredAccounts() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<User> expired =
                userRepository.findByAccountTypeInAndExpiresAtBefore(
                        List.of(AccountType.DEMO, AccountType.SANDBOX), now);
        if (expired.isEmpty()) {
            return 0;
        }
        userRepository.deleteAll(expired);
        log.info("Cleaned up {} expired demo/sandbox account(s).", expired.size());
        return expired.size();
    }
}
