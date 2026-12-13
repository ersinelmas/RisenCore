package com.risencore.risencore_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record WeeklyInsightsDTO(
        LocalDate periodStart,
        LocalDate periodEnd,
        int overallScore,
        boolean hasActivity,
        TaskSummary taskSummary,
        HabitSummary habitSummary,
        BudgetSummary budgetSummary,
        WellnessSummary wellnessSummary,
        List<InsightHighlight> highlights) {

    public record TaskSummary(
            int total, int completed, int pending, int completionRate, int previousWeekCompleted) {}

    public record HabitSummary(
            int totalHabits,
            int completionsThisWeek,
            int previousWeekCompletions,
            String topHabitName,
            int longestStreakDays,
            int consistencyRate) {}

    public record BudgetSummary(
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            BigDecimal netBalance,
            BigDecimal previousWeekExpense,
            Integer expenseChangePercent,
            String topExpenseCategory,
            BigDecimal topExpenseAmount) {}

    public record WellnessSummary(
            int totalEntries,
            Double avgWaterLiters,
            Double avgSleepHours,
            Double totalExerciseMinutes,
            Double avgDailySteps) {}

    public record InsightHighlight(String code, String severity, Map<String, Object> params) {}
}
