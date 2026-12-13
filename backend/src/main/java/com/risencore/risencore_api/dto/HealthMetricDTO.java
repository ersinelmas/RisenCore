package com.risencore.risencore_api.dto;

import com.risencore.risencore_api.domain.HealthMetricType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthMetricDTO {
    private Long id;

    @NotNull(message = "Metric type is required")
    private HealthMetricType type;

    @NotNull(message = "Value is required")
    @PositiveOrZero(message = "Value must be zero or greater")
    private Double value;

    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit cannot exceed 20 characters")
    private String unit;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @Size(max = 200, message = "Notes cannot exceed 200 characters")
    private String notes;
}
