package com.risencore.risencore_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.risencore.risencore_api.domain.HealthMetric;
import com.risencore.risencore_api.domain.HealthMetricType;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.HealthMetricDTO;
import com.risencore.risencore_api.exception.QuotaExceededException;
import com.risencore.risencore_api.exception.ResourceNotFoundException;
import com.risencore.risencore_api.mapper.HealthMapper;
import com.risencore.risencore_api.repository.HealthMetricRepository;
import com.risencore.risencore_api.repository.UserRepository;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class HealthServiceImplTest {

    @Mock private HealthMetricRepository healthMetricRepository;

    @Mock private UserRepository userRepository;

    @Mock private HealthMapper healthMapper;

    @Mock private SecurityContext securityContext;

    @Mock private Authentication authentication;

    @InjectMocks private HealthServiceImpl healthService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("healthUser");

        ReflectionTestUtils.setField(healthService, "maxWellnessPerUser", 200L);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(user.getUsername());
        when(authentication.getName()).thenReturn(user.getUsername());
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
    }

    @Test
    @DisplayName("createMetric should map DTO to entity, set user and return DTO")
    void createMetric_savesWithCurrentUser() {
        HealthMetricDTO request =
                new HealthMetricDTO(
                        null, HealthMetricType.WATER, 2.5, "L", LocalDate.now(), "Hydrated");

        HealthMetric mapped = new HealthMetric();
        HealthMetric saved = new HealthMetric();
        saved.setId(10L);
        saved.setType(HealthMetricType.WATER);
        saved.setValue(2.5);
        saved.setUnit("L");
        saved.setDate(request.getDate());
        saved.setNotes(request.getNotes());
        saved.setUser(user);

        HealthMetricDTO savedDto =
                new HealthMetricDTO(
                        10L, HealthMetricType.WATER, 2.5, "L", request.getDate(), "Hydrated");

        when(healthMetricRepository.countByUserId(user.getId())).thenReturn(0L);
        when(healthMapper.healthMetricDTOToHealthMetric(request)).thenReturn(mapped);
        when(healthMetricRepository.save(any(HealthMetric.class))).thenReturn(saved);
        when(healthMapper.healthMetricToHealthMetricDTO(saved)).thenReturn(savedDto);

        HealthMetricDTO result = healthService.createMetric(request);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getUnit()).isEqualTo("L");
        verify(healthMetricRepository).save(any(HealthMetric.class));
    }

    @Test
    @DisplayName("createMetric should throw QuotaExceededException when user limit is reached")
    void createMetric_quotaExceeded_throws() {
        ReflectionTestUtils.setField(healthService, "maxWellnessPerUser", 2L);
        when(healthMetricRepository.countByUserId(user.getId())).thenReturn(2L);

        HealthMetricDTO request =
                new HealthMetricDTO(
                        null, HealthMetricType.STEPS, 8000.0, "steps", LocalDate.now(), null);

        assertThrows(QuotaExceededException.class, () -> healthService.createMetric(request));
        verify(healthMetricRepository, never()).save(any());
    }

    @Test
    @DisplayName("getMetricsByType should map entities to DTOs for the current user")
    void getMetricsByType_returnsMappedDtos() {
        HealthMetric metric = new HealthMetric();
        metric.setId(5L);
        metric.setType(HealthMetricType.EXERCISE);
        metric.setValue(45.0);
        metric.setUnit("min");
        metric.setDate(LocalDate.now());
        metric.setUser(user);

        HealthMetricDTO dto =
                new HealthMetricDTO(
                        5L, HealthMetricType.EXERCISE, 45.0, "min", metric.getDate(), null);

        when(healthMetricRepository.findByUserIdAndType(user.getId(), HealthMetricType.EXERCISE))
                .thenReturn(Collections.singletonList(metric));
        when(healthMapper.healthMetricToHealthMetricDTO(metric)).thenReturn(dto);

        var results = healthService.getMetricsByType(HealthMetricType.EXERCISE);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getType()).isEqualTo(HealthMetricType.EXERCISE);
    }

    @Test
    @DisplayName("createMetric should throw when current user cannot be resolved")
    void createMetric_userNotFound() {
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.empty());

        HealthMetricDTO request =
                new HealthMetricDTO(
                        null, HealthMetricType.WATER, 2.0, "L", LocalDate.now(), "notes");

        assertThrows(IllegalStateException.class, () -> healthService.createMetric(request));
    }

    @Test
    @DisplayName("deleteMetric should delete when the metric belongs to the current user")
    void deleteMetric_ownedByCurrentUser_deletes() {
        HealthMetric metric = new HealthMetric();
        metric.setId(7L);
        metric.setUser(user);

        when(healthMetricRepository.findById(7L)).thenReturn(Optional.of(metric));

        healthService.deleteMetric(7L);

        verify(healthMetricRepository).deleteById(7L);
    }

    @Test
    @DisplayName("deleteMetric should reject deletion when the metric belongs to another user")
    void deleteMetric_ownedByAnotherUser_throwsAndDoesNotDelete() {
        User otherUser = new User();
        otherUser.setId(2L);

        HealthMetric metric = new HealthMetric();
        metric.setId(7L);
        metric.setUser(otherUser);

        when(healthMetricRepository.findById(7L)).thenReturn(Optional.of(metric));

        assertThrows(ResourceNotFoundException.class, () -> healthService.deleteMetric(7L));
        verify(healthMetricRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteMetric should throw ResourceNotFoundException when metric does not exist")
    void deleteMetric_notFound_throws() {
        when(healthMetricRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> healthService.deleteMetric(99L));
        verify(healthMetricRepository, never()).deleteById(any());
    }
}
