package com.risencore.risencore_api.repository;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.User;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Boolean existsByUsername(String username);

    long countByAccountType(AccountType accountType);

    List<User> findByAccountTypeInAndExpiresAtBefore(
            Collection<AccountType> accountTypes, LocalDateTime cutoff);
}
