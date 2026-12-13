package com.risencore.risencore_api.dto;

import com.risencore.risencore_api.domain.AccountType;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDataExportDTO {
    private LocalDateTime exportedAt;
    private String username;
    private AccountType accountType;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private List<TaskResponseDTO> tasks;
    private List<HabitResponseDTO> habits;
    private List<TransactionDTO> transactions;
    private List<HealthMetricDTO> wellnessMetrics;
}
