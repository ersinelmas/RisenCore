package com.risencore.risencore_api.service;

import com.risencore.risencore_api.domain.*;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO.BudgetSummary;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO.HabitSummary;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO.InsightHighlight;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO.TaskSummary;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO.WellnessSummary;
import com.risencore.risencore_api.repository.HabitRepository;
import com.risencore.risencore_api.repository.HealthMetricRepository;
import com.risencore.risencore_api.repository.TaskRepository;
import com.risencore.risencore_api.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final TaskRepository taskRepository;
    private final TransactionRepository transactionRepository;
    private final HabitRepository habitRepository;
    private final HealthMetricRepository healthMetricRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public WeeklyInsightsDTO generateWeeklyReview() {
        User currentUser = userService.getCurrentUser();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate periodStart = today.minusDays(6);
        LocalDate prevStart = today.minusDays(13);
        LocalDate prevEnd = today.minusDays(7);

        List<Task> allTasks = taskRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        List<Habit> habits = habitRepository.findByUser(currentUser);
        List<Transaction> allTransactions =
                transactionRepository.findByUserIdOrderByTransactionDateDesc(currentUser.getId());
        List<HealthMetric> currentWellness =
                healthMetricRepository
                        .findByUserIdAndDateAfter(currentUser.getId(), periodStart.minusDays(1))
                        .stream()
                        .filter(m -> !m.getDate().isAfter(today))
                        .toList();

        TaskSummary taskSummary =
                buildTaskSummary(allTasks, periodStart, today, prevStart, prevEnd);
        HabitSummary habitSummary =
                buildHabitSummary(habits, periodStart, today, prevStart, prevEnd);
        BudgetSummary budgetSummary =
                buildBudgetSummary(allTransactions, periodStart, today, prevStart, prevEnd);
        WellnessSummary wellnessSummary = buildWellnessSummary(currentWellness);

        int wellnessActiveDays =
                (int) currentWellness.stream().map(HealthMetric::getDate).distinct().count();

        boolean hasActivity =
                taskSummary.total() > 0
                        || taskSummary.pending() > 0
                        || habitSummary.completionsThisWeek() > 0
                        || !allTransactions.isEmpty()
                        || wellnessSummary.totalEntries() > 0;

        int overallScore =
                computeOverallScore(
                        hasActivity,
                        taskSummary,
                        !habits.isEmpty(),
                        habitSummary.consistencyRate(),
                        wellnessActiveDays);

        List<InsightHighlight> highlights =
                buildHighlights(
                        hasActivity, taskSummary, habitSummary, budgetSummary, wellnessActiveDays);

        return new WeeklyInsightsDTO(
                periodStart,
                today,
                overallScore,
                hasActivity,
                taskSummary,
                habitSummary,
                budgetSummary,
                wellnessSummary,
                highlights);
    }

    private TaskSummary buildTaskSummary(
            List<Task> allTasks,
            LocalDate periodStart,
            LocalDate periodEnd,
            LocalDate prevStart,
            LocalDate prevEnd) {
        List<Task> currentTasks =
                allTasks.stream()
                        .filter(
                                t ->
                                        t.getCreatedAt() == null
                                                || isWithin(
                                                        t.getCreatedAt().toLocalDate(),
                                                        periodStart,
                                                        periodEnd))
                        .toList();
        int total = currentTasks.size();
        int completed = (int) currentTasks.stream().filter(Task::isCompleted).count();
        int pending = (int) allTasks.stream().filter(t -> !t.isCompleted()).count();
        int completionRate = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);

        int prevCompleted =
                (int)
                        allTasks.stream()
                                .filter(Task::isCompleted)
                                .filter(
                                        t ->
                                                t.getCreatedAt() != null
                                                        && isWithin(
                                                                t.getCreatedAt().toLocalDate(),
                                                                prevStart,
                                                                prevEnd))
                                .count();

        return new TaskSummary(total, completed, pending, completionRate, prevCompleted);
    }

    private HabitSummary buildHabitSummary(
            List<Habit> habits,
            LocalDate periodStart,
            LocalDate periodEnd,
            LocalDate prevStart,
            LocalDate prevEnd) {
        int completionsThisWeek = 0;
        int prevCompletions = 0;
        String topHabitName = null;
        int topHabitCount = 0;
        int longestStreak = 0;
        int expectedTargets = 0;

        for (Habit habit : habits) {
            expectedTargets += Math.max(habit.getTargetCount(), 1);
            Set<LocalDate> dates =
                    habit.getCompletions().stream()
                            .map(HabitCompletion::getCompletionDate)
                            .collect(Collectors.toSet());

            int thisWeekCount =
                    (int) dates.stream().filter(d -> isWithin(d, periodStart, periodEnd)).count();
            int lastWeekCount =
                    (int) dates.stream().filter(d -> isWithin(d, prevStart, prevEnd)).count();

            completionsThisWeek += thisWeekCount;
            prevCompletions += lastWeekCount;

            if (thisWeekCount > topHabitCount) {
                topHabitCount = thisWeekCount;
                topHabitName = habit.getName();
            }

            longestStreak = Math.max(longestStreak, computeStreak(dates, periodEnd));
        }

        int consistencyRate =
                expectedTargets == 0
                        ? 0
                        : Math.min(
                                100,
                                (int) Math.round(completionsThisWeek * 100.0 / expectedTargets));

        return new HabitSummary(
                habits.size(),
                completionsThisWeek,
                prevCompletions,
                topHabitName,
                longestStreak,
                consistencyRate);
    }

    private int computeStreak(Set<LocalDate> completionDates, LocalDate today) {
        if (completionDates.isEmpty()) {
            return 0;
        }
        LocalDate cursor = completionDates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (completionDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private BudgetSummary buildBudgetSummary(
            List<Transaction> allTransactions,
            LocalDate periodStart,
            LocalDate periodEnd,
            LocalDate prevStart,
            LocalDate prevEnd) {
        List<Transaction> currentTx =
                allTransactions.stream()
                        .filter(tx -> isWithin(tx.getTransactionDate(), periodStart, periodEnd))
                        .toList();
        List<Transaction> prevTx =
                allTransactions.stream()
                        .filter(tx -> isWithin(tx.getTransactionDate(), prevStart, prevEnd))
                        .toList();

        BigDecimal income = sumByType(currentTx, TransactionType.INCOME);
        BigDecimal expense = sumByType(currentTx, TransactionType.EXPENSE);
        BigDecimal netBalance = income.subtract(expense);
        BigDecimal prevExpense = sumByType(prevTx, TransactionType.EXPENSE);

        Integer expenseChangePercent = null;
        if (prevExpense.compareTo(BigDecimal.ZERO) > 0) {
            expenseChangePercent =
                    expense.subtract(prevExpense)
                            .multiply(BigDecimal.valueOf(100))
                            .divide(prevExpense, 0, RoundingMode.HALF_UP)
                            .intValue();
        }

        Map<Category, BigDecimal> byCategory =
                currentTx.stream()
                        .filter(tx -> tx.getType() == TransactionType.EXPENSE)
                        .collect(
                                Collectors.groupingBy(
                                        Transaction::getCategory,
                                        Collectors.reducing(
                                                BigDecimal.ZERO,
                                                Transaction::getAmount,
                                                BigDecimal::add)));

        Map.Entry<Category, BigDecimal> topCategory =
                byCategory.entrySet().stream()
                        .max(Comparator.comparing(Map.Entry::getValue))
                        .orElse(null);

        return new BudgetSummary(
                income,
                expense,
                netBalance,
                prevExpense,
                expenseChangePercent,
                topCategory != null ? topCategory.getKey().name() : null,
                topCategory != null
                        ? topCategory.getValue().setScale(2, RoundingMode.HALF_UP)
                        : null);
    }

    private BigDecimal sumByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(tx -> tx.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private WellnessSummary buildWellnessSummary(List<HealthMetric> entries) {
        return new WellnessSummary(
                entries.size(),
                averageFor(entries, HealthMetricType.WATER, 1),
                averageFor(entries, HealthMetricType.SLEEP, 1),
                sumFor(entries, HealthMetricType.EXERCISE, 0),
                averageFor(entries, HealthMetricType.STEPS, 0));
    }

    private Double averageFor(
            List<HealthMetric> entries, HealthMetricType type, int decimalPlaces) {
        var values =
                entries.stream()
                        .filter(e -> e.getType() == type)
                        .mapToDouble(HealthMetric::getValue)
                        .summaryStatistics();
        if (values.getCount() == 0) {
            return null;
        }
        return round(values.getAverage(), decimalPlaces);
    }

    private Double sumFor(List<HealthMetric> entries, HealthMetricType type, int decimalPlaces) {
        var values =
                entries.stream()
                        .filter(e -> e.getType() == type)
                        .mapToDouble(HealthMetric::getValue)
                        .summaryStatistics();
        if (values.getCount() == 0) {
            return null;
        }
        return round(values.getSum(), decimalPlaces);
    }

    private double round(double value, int decimalPlaces) {
        return BigDecimal.valueOf(value)
                .setScale(decimalPlaces, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private int computeOverallScore(
            boolean hasActivity,
            TaskSummary taskSummary,
            boolean hasHabits,
            int habitConsistency,
            int wellnessActiveDays) {
        if (!hasActivity) {
            return 0;
        }
        double taskScore = taskSummary.total() > 0 ? taskSummary.completionRate() : 50.0;
        double habitScore = hasHabits ? habitConsistency : 0.0;
        double wellnessScore = Math.min(100.0, (wellnessActiveDays / 5.0) * 100.0);

        double weighted = (taskScore * 0.35) + (habitScore * 0.35) + (wellnessScore * 0.30);
        return (int) Math.min(100, Math.max(0, Math.round(weighted)));
    }

    private List<InsightHighlight> buildHighlights(
            boolean hasActivity,
            TaskSummary taskSummary,
            HabitSummary habitSummary,
            BudgetSummary budgetSummary,
            int wellnessActiveDays) {
        List<InsightHighlight> highlights = new ArrayList<>();
        if (!hasActivity) {
            highlights.add(new InsightHighlight("GET_STARTED", "info", Map.of()));
            return highlights;
        }

        if (taskSummary.total() > 0 && taskSummary.completionRate() >= 70) {
            highlights.add(
                    new InsightHighlight(
                            "HIGH_PRODUCTIVITY",
                            "positive",
                            Map.of(
                                    "rate", taskSummary.completionRate(),
                                    "completed", taskSummary.completed())));
        } else if (taskSummary.pending() > 0) {
            highlights.add(
                    new InsightHighlight(
                            "PENDING_TASKS_REMINDER",
                            "info",
                            Map.of("count", taskSummary.pending())));
        }

        if (habitSummary.longestStreakDays() >= 3 && habitSummary.topHabitName() != null) {
            highlights.add(
                    new InsightHighlight(
                            "STRONG_HABIT_STREAK",
                            "positive",
                            Map.of(
                                    "habit", habitSummary.topHabitName(),
                                    "days", habitSummary.longestStreakDays())));
        }

        if (budgetSummary.expenseChangePercent() != null) {
            int delta = budgetSummary.expenseChangePercent();
            if (delta <= -10) {
                highlights.add(
                        new InsightHighlight(
                                "EXPENSE_REDUCED", "positive", Map.of("percent", Math.abs(delta))));
            } else if (delta >= 15) {
                highlights.add(
                        new InsightHighlight(
                                "EXPENSE_INCREASED", "warning", Map.of("percent", delta)));
            }
        }

        if (budgetSummary.topExpenseCategory() != null) {
            highlights.add(
                    new InsightHighlight(
                            "TOP_EXPENSE_CATEGORY",
                            "info",
                            Map.of(
                                    "category", budgetSummary.topExpenseCategory(),
                                    "amount", budgetSummary.topExpenseAmount())));
        }

        if (wellnessActiveDays >= 3 && highlights.size() < 4) {
            highlights.add(
                    new InsightHighlight(
                            "WELLNESS_CONSISTENT", "positive", Map.of("days", wellnessActiveDays)));
        }

        return highlights.stream().limit(4).toList();
    }

    private boolean isWithin(LocalDate date, LocalDate start, LocalDate end) {
        return date != null && !date.isBefore(start) && !date.isAfter(end);
    }
}
