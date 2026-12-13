package com.risencore.risencore_api.service;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.ChangePasswordRequestDTO;
import com.risencore.risencore_api.dto.HealthMetricDTO;
import com.risencore.risencore_api.dto.TaskResponseDTO;
import com.risencore.risencore_api.dto.UserDTO;
import com.risencore.risencore_api.dto.UserDataExportDTO;
import com.risencore.risencore_api.exception.ResourceNotFoundException;
import com.risencore.risencore_api.mapper.HabitMapper;
import com.risencore.risencore_api.mapper.HealthMapper;
import com.risencore.risencore_api.mapper.TaskMapper;
import com.risencore.risencore_api.mapper.TransactionMapper;
import com.risencore.risencore_api.mapper.UserMapper;
import com.risencore.risencore_api.repository.HabitRepository;
import com.risencore.risencore_api.repository.HealthMetricRepository;
import com.risencore.risencore_api.repository.TaskRepository;
import com.risencore.risencore_api.repository.TransactionRepository;
import com.risencore.risencore_api.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TaskRepository taskRepository;
    private final HabitRepository habitRepository;
    private final TransactionRepository transactionRepository;
    private final HealthMetricRepository healthMetricRepository;
    private final TaskMapper taskMapper;
    private final HabitMapper habitMapper;
    private final TransactionMapper transactionMapper;
    private final HealthMapper healthMapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userMapper.usersToUserDTOs(userRepository.findAll());
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequestDTO request) {
        User currentUser = getCurrentUser();

        if (currentUser.getAccountType() == AccountType.DEMO) {
            throw new IllegalArgumentException(
                    "Password cannot be changed for temporary demo accounts.");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException("Wrong current password");
        }

        if (!request.getNewPassword().equals(request.getConfirmationPassword())) {
            throw new IllegalArgumentException(
                    "New password and confirmation password do not match");
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDataExportDTO exportCurrentUserData() {
        User currentUser = getCurrentUser();

        List<TaskResponseDTO> tasks =
                taskRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                        .map(taskMapper::taskToTaskResponseDTO)
                        .toList();
        var habits = habitMapper.toDtoList(habitRepository.findByUser(currentUser));
        var transactions =
                transactionMapper.toDtoList(
                        transactionRepository.findByUserIdOrderByTransactionDateDesc(
                                currentUser.getId()));
        List<HealthMetricDTO> wellness =
                healthMetricRepository.findByUserId(currentUser.getId()).stream()
                        .map(healthMapper::healthMetricToHealthMetricDTO)
                        .toList();

        return new UserDataExportDTO(
                LocalDateTime.now(ZoneOffset.UTC),
                currentUser.getUsername(),
                currentUser.getAccountType(),
                currentUser.getCreatedAt(),
                currentUser.getExpiresAt(),
                tasks,
                habits,
                transactions,
                wellness);
    }

    @Override
    @Transactional
    public void deleteCurrentUserAccount() {
        User currentUser = getCurrentUser();
        if (currentUser.getAccountType() == AccountType.ADMIN
                || currentUser.getRoles().contains(Role.ADMIN)) {
            throw new IllegalArgumentException("Admin accounts cannot be self-deleted.");
        }
        userRepository.delete(currentUser);
    }

    @Override
    @Transactional
    public void promoteUserToAdmin(String username) {
        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "User not found with username: " + username));

        user.getRoles().add(Role.ADMIN);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void demoteUserFromAdmin(String username) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && username.equals(auth.getName())) {
            throw new IllegalArgumentException("Admin cannot demote their own account.");
        }

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "User not found with username: " + username));

        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new IllegalArgumentException("User is not an admin");
        }

        user.getRoles().remove(Role.ADMIN);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User currentUser = getCurrentUser();

        if (currentUser.getId().equals(userId)) {
            throw new IllegalArgumentException("Admin cannot delete their own account.");
        }

        User userToDelete =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        userRepository.delete(userToDelete);
    }

    @Override
    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Current user not found in database"));
    }
}
