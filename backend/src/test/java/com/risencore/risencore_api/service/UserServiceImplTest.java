package com.risencore.risencore_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.risencore.risencore_api.domain.AccountType;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.ChangePasswordRequestDTO;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private UserMapper userMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private TaskRepository taskRepository;
    @Mock private HabitRepository habitRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private HealthMetricRepository healthMetricRepository;
    @Mock private TaskMapper taskMapper;
    @Mock private HabitMapper habitMapper;
    @Mock private TransactionMapper transactionMapper;
    @Mock private HealthMapper healthMapper;
    @Mock private SecurityContext securityContext;
    @Mock private Authentication authentication;

    @InjectMocks private UserServiceImpl userService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("jane");
        currentUser.setPassword("encoded");
        currentUser.setAccountType(AccountType.SANDBOX);
        currentUser.setRoles(Set.of(Role.USER));

        Mockito.lenient().when(authentication.getName()).thenReturn(currentUser.getUsername());
        Mockito.lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        Mockito.lenient()
                .when(userRepository.findByUsername(currentUser.getUsername()))
                .thenReturn(Optional.of(currentUser));
    }

    @Test
    @DisplayName("getAllUsers should map entities to DTOs")
    void getAllUsers_mapsDtos() {
        UserDTO dto = new UserDTO();
        dto.setUsername("jane");

        when(userRepository.findAll()).thenReturn(List.of(currentUser));
        when(userMapper.usersToUserDTOs(List.of(currentUser))).thenReturn(List.of(dto));

        List<UserDTO> results = userService.getAllUsers();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getUsername()).isEqualTo("jane");
    }

    @Test
    @DisplayName("changePassword should validate current password and confirmation")
    void changePassword_validatesInput() {
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword("old");
        request.setNewPassword("newPass123");
        request.setConfirmationPassword("newPass123");

        when(passwordEncoder.matches("old", currentUser.getPassword())).thenReturn(true);
        when(passwordEncoder.encode("newPass123")).thenReturn("encodedNew");

        userService.changePassword(request);

        verify(userRepository).save(currentUser);
        assertThat(currentUser.getPassword()).isEqualTo("encodedNew");
    }

    @Test
    @DisplayName("changePassword should reject DEMO accounts")
    void changePassword_rejectsDemoAccount() {
        currentUser.setAccountType(AccountType.DEMO);
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword("old");
        request.setNewPassword("newPass123");
        request.setConfirmationPassword("newPass123");

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("changePassword should throw when current password mismatch")
    void changePassword_wrongCurrentPassword() {
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword("wrong");
        request.setNewPassword("newPass123");
        request.setConfirmationPassword("newPass123");

        when(passwordEncoder.matches("wrong", currentUser.getPassword())).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("changePassword should throw when confirmation does not match")
    void changePassword_confirmationMismatch() {
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword("old");
        request.setNewPassword("newPass123");
        request.setConfirmationPassword("different123");

        when(passwordEncoder.matches("old", currentUser.getPassword())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("exportCurrentUserData should assemble user data DTO")
    void exportCurrentUserData_returnsData() {
        when(taskRepository.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(Collections.emptyList());
        when(habitRepository.findByUser(currentUser)).thenReturn(Collections.emptyList());
        when(habitMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());
        when(transactionRepository.findByUserIdOrderByTransactionDateDesc(1L))
                .thenReturn(Collections.emptyList());
        when(transactionMapper.toDtoList(Collections.emptyList()))
                .thenReturn(Collections.emptyList());
        when(healthMetricRepository.findByUserId(1L)).thenReturn(Collections.emptyList());

        UserDataExportDTO export = userService.exportCurrentUserData();

        assertThat(export.getUsername()).isEqualTo("jane");
        assertThat(export.getAccountType()).isEqualTo(AccountType.SANDBOX);
    }

    @Test
    @DisplayName("deleteCurrentUserAccount should delete sandbox user and reject admin self-delete")
    void deleteCurrentUserAccount_deletesSandboxAndRejectsAdmin() {
        userService.deleteCurrentUserAccount();
        verify(userRepository).delete(currentUser);

        currentUser.setAccountType(AccountType.ADMIN);
        currentUser.setRoles(Set.of(Role.ADMIN));
        assertThrows(IllegalArgumentException.class, () -> userService.deleteCurrentUserAccount());
    }

    @Test
    @DisplayName("promoteUserToAdmin should add ADMIN role")
    void promoteUserToAdmin_addsRole() {
        User target = new User();
        target.setUsername("target");
        target.setRoles(new HashSet<>(Set.of(Role.USER)));

        when(userRepository.findByUsername("target")).thenReturn(Optional.of(target));

        userService.promoteUserToAdmin("target");

        assertThat(target.getRoles()).contains(Role.ADMIN);
        verify(userRepository).save(target);
    }

    @Test
    @DisplayName(
            "demoteUserFromAdmin should prevent self-demotion and remove ADMIN role from others")
    void demoteUserFromAdmin_preventsSelfDemoteAndDemotesOther() {
        assertThrows(
                IllegalArgumentException.class,
                () -> userService.demoteUserFromAdmin(currentUser.getUsername()));
        verify(userRepository, never()).save(any(User.class));

        User otherAdmin = new User();
        otherAdmin.setUsername("otherAdmin");
        otherAdmin.setRoles(new HashSet<>(Set.of(Role.USER, Role.ADMIN)));

        when(userRepository.findByUsername("otherAdmin")).thenReturn(Optional.of(otherAdmin));

        userService.demoteUserFromAdmin("otherAdmin");

        assertThat(otherAdmin.getRoles()).doesNotContain(Role.ADMIN);
        assertThat(otherAdmin.getRoles()).contains(Role.USER);
        verify(userRepository).save(otherAdmin);
    }

    @Test
    @DisplayName("deleteUser should prevent deleting self and require existence")
    void deleteUser_selfDeleteAndMissingUser() {
        assertThrows(
                IllegalArgumentException.class, () -> userService.deleteUser(currentUser.getId()));

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
    }
}
