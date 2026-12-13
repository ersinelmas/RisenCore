package com.risencore.risencore_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.risencore.risencore_api.domain.*;
import com.risencore.risencore_api.dto.WeeklyInsightsDTO;
import com.risencore.risencore_api.repository.HabitRepository;
import com.risencore.risencore_api.repository.HealthMetricRepository;
import com.risencore.risencore_api.repository.TaskRepository;
import com.risencore.risencore_api.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceImplTest {

    @Mock private TaskRepository taskRepository;

    @Mock private TransactionRepository transactionRepository;

    @Mock private HabitRepository habitRepository;

    @Mock private HealthMetricRepository healthMetricRepository;

    @Mock private UserService userService;

    @InjectMocks private AnalyticsServiceImpl analyticsService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("analyticsUser");

        when(userService.getCurrentUser()).thenReturn(user);
    }

    @Test
    @DisplayName("generateWeeklyReview should return zero score and GET_STARTED when no activity")
    void generateWeeklyReview_noActivity() {
        when(taskRepository.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(Collections.emptyList());
        when(habitRepository.findByUser(user)).thenReturn(Collections.emptyList());
        when(transactionRepository.findByUserIdOrderByTransactionDateDesc(1L))
                .thenReturn(Collections.emptyList());
        when(healthMetricRepository.findByUserIdAndDateAfter(eq(1L), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        WeeklyInsightsDTO insights = analyticsService.generateWeeklyReview();

        assertThat(insights.hasActivity()).isFalse();
        assertThat(insights.overallScore()).isZero();
        assertThat(insights.highlights()).extracting("code").containsExactly("GET_STARTED");
    }

    @Test
    @DisplayName("generateWeeklyReview should compute local scores, streaks, and budget deltas")
    void generateWeeklyReview_computesScoresAndHighlights() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        Task doneTask = new Task();
        doneTask.setDescription("Finish report");
        doneTask.setCompleted(true);
        doneTask.setCreatedAt(now.minusDays(1));

        Habit habit = new Habit();
        habit.setName("Morning Reading");
        habit.setTargetCount(3);
        habit.setUser(user);
        for (int i = 0; i < 3; i++) {
            HabitCompletion c = new HabitCompletion();
            c.setHabit(habit);
            c.setCompletionDate(today.minusDays(i));
            habit.getCompletions().add(c);
        }

        Transaction thisWeekExpense = new Transaction();
        thisWeekExpense.setAmount(new BigDecimal("50.00"));
        thisWeekExpense.setCategory(Category.GROCERIES);
        thisWeekExpense.setType(TransactionType.EXPENSE);
        thisWeekExpense.setTransactionDate(today.minusDays(1));

        Transaction prevWeekExpense = new Transaction();
        prevWeekExpense.setAmount(new BigDecimal("100.00"));
        prevWeekExpense.setCategory(Category.GROCERIES);
        prevWeekExpense.setType(TransactionType.EXPENSE);
        prevWeekExpense.setTransactionDate(today.minusDays(9));

        HealthMetric water = new HealthMetric();
        water.setType(HealthMetricType.WATER);
        water.setValue(2.5);
        water.setUnit("L");
        water.setDate(today);

        when(taskRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(doneTask));
        when(habitRepository.findByUser(user)).thenReturn(List.of(habit));
        when(transactionRepository.findByUserIdOrderByTransactionDateDesc(1L))
                .thenReturn(List.of(thisWeekExpense, prevWeekExpense));
        when(healthMetricRepository.findByUserIdAndDateAfter(eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(water));

        WeeklyInsightsDTO insights = analyticsService.generateWeeklyReview();

        assertThat(insights.hasActivity()).isTrue();
        assertThat(insights.overallScore()).isGreaterThan(50);
        assertThat(insights.taskSummary().completionRate()).isEqualTo(100);
        assertThat(insights.habitSummary().longestStreakDays()).isEqualTo(3);
        assertThat(insights.budgetSummary().expenseChangePercent()).isEqualTo(-50);
        assertThat(insights.budgetSummary().topExpenseCategory()).isEqualTo("GROCERIES");
        assertThat(insights.wellnessSummary().avgWaterLiters()).isEqualTo(2.5);
        assertThat(insights.highlights())
                .extracting("code")
                .contains("HIGH_PRODUCTIVITY", "STRONG_HABIT_STREAK", "EXPENSE_REDUCED");
    }
}
