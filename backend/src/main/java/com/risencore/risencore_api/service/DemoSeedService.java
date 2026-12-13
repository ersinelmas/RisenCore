package com.risencore.risencore_api.service;

import com.risencore.risencore_api.domain.*;
import com.risencore.risencore_api.exception.QuotaExceededException;
import com.risencore.risencore_api.repository.*;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DemoSeedService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final HabitRepository habitRepository;
    private final HabitCompletionRepository habitCompletionRepository;
    private final TransactionRepository transactionRepository;
    private final HealthMetricRepository healthMetricRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.enabled:true}")
    private boolean demoEnabled;

    @Value("${app.demo.ttl-hours:24}")
    private int demoTtlHours;

    @Value("${app.demo.max-accounts:100}")
    private long maxDemoAccounts;

    @Transactional
    public User createIsolatedDemoUser() {
        if (!demoEnabled) {
            throw new IllegalStateException("Demo mode is currently disabled.");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<User> expired =
                userRepository.findByAccountTypeInAndExpiresAtBefore(
                        List.of(AccountType.DEMO, AccountType.SANDBOX), now);
        if (!expired.isEmpty()) {
            userRepository.deleteAll(expired);
        }

        if (userRepository.countByAccountType(AccountType.DEMO) >= maxDemoAccounts) {
            throw new QuotaExceededException(
                    "Demo capacity is temporarily full. Please try again shortly.");
        }

        String username = generateUniqueDemoUsername();
        User demoUser = new User();
        demoUser.setUsername(username);
        demoUser.setPassword(passwordEncoder.encode(randomToken(24)));
        demoUser.setAccountType(AccountType.DEMO);
        demoUser.setRoles(Set.of(Role.USER));
        demoUser.setCreatedAt(now);
        demoUser.setLastActiveAt(now);
        demoUser.setExpiresAt(now.plusHours(demoTtlHours));
        demoUser = userRepository.save(demoUser);

        seedTasks(demoUser, now);
        seedHabits(demoUser, now.toLocalDate());
        seedTransactions(demoUser, now.toLocalDate());
        seedWellness(demoUser, now.toLocalDate());

        return demoUser;
    }

    private String generateUniqueDemoUsername() {
        for (int i = 0; i < 5; i++) {
            String candidate = "demo_" + randomToken(4);
            if (!userRepository.existsByUsername(candidate)) {
                return candidate;
            }
        }
        return "demo_" + randomToken(6);
    }

    private String randomToken(int byteCount) {
        byte[] bytes = new byte[byteCount];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(byteCount * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void seedTasks(User user, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        List<Task> tasks =
                List.of(
                        buildTask(
                                user,
                                "Review weekly focus goals",
                                true,
                                today.minusDays(1),
                                now.minusDays(2)),
                        buildTask(
                                user,
                                "Organize study and reading notes",
                                true,
                                today.minusDays(2),
                                now.minusDays(3)),
                        buildTask(
                                user,
                                "Prepare monthly budget check-in",
                                true,
                                today.minusDays(3),
                                now.minusDays(4)),
                        buildTask(
                                user,
                                "Plan outdoor weekend walk",
                                false,
                                today.plusDays(1),
                                now.minusDays(1)),
                        buildTask(user, "Clean up workspace desk", false, today.plusDays(2), now),
                        buildTask(
                                user,
                                "Draft next sprint learning checklist",
                                false,
                                today.plusDays(3),
                                now),
                        buildTask(
                                user,
                                "Archive completed project notes",
                                true,
                                today.minusDays(8),
                                now.minusDays(9)),
                        buildTask(
                                user,
                                "Update reading list for the month",
                                true,
                                today.minusDays(10),
                                now.minusDays(11)));
        taskRepository.saveAll(tasks);
    }

    private Task buildTask(
            User user,
            String description,
            boolean completed,
            LocalDate dueDate,
            LocalDateTime createdAt) {
        Task task = new Task();
        task.setUser(user);
        task.setDescription(description);
        task.setCompleted(completed);
        task.setDueDate(dueDate);
        task.setCreatedAt(createdAt);
        task.setUpdatedAt(createdAt);
        return task;
    }

    private void seedHabits(User user, LocalDate today) {
        Habit reading =
                buildHabit(
                        user, "Morning Reading", "Read 20 pages before work", Frequency.DAILY, 7);
        Habit walk =
                buildHabit(
                        user, "Evening Walk", "30-minute brisk walk outdoors", Frequency.DAILY, 5);
        Habit deepWork =
                buildHabit(
                        user,
                        "Deep Focus Session",
                        "90 minutes distraction-free block",
                        Frequency.WEEKLY,
                        4);
        List<Habit> savedHabits = habitRepository.saveAll(List.of(reading, walk, deepWork));

        // 5-day active streak on Morning Reading + prior week completions
        for (int offset : new int[] {0, 1, 2, 3, 4, 6, 8, 9, 10, 12}) {
            habitCompletionRepository.save(
                    buildCompletion(savedHabits.get(0), today.minusDays(offset)));
        }
        // Evening Walk completions
        for (int offset : new int[] {0, 2, 3, 5, 7, 9, 11, 13}) {
            habitCompletionRepository.save(
                    buildCompletion(savedHabits.get(1), today.minusDays(offset)));
        }
        // Deep Focus completions
        for (int offset : new int[] {1, 3, 5, 8, 11}) {
            habitCompletionRepository.save(
                    buildCompletion(savedHabits.get(2), today.minusDays(offset)));
        }
    }

    private Habit buildHabit(
            User user, String name, String description, Frequency frequency, int targetCount) {
        Habit habit = new Habit();
        habit.setUser(user);
        habit.setName(name);
        habit.setDescription(description);
        habit.setFrequency(frequency);
        habit.setTargetCount(targetCount);
        return habit;
    }

    private HabitCompletion buildCompletion(Habit habit, LocalDate date) {
        HabitCompletion completion = new HabitCompletion();
        completion.setHabit(habit);
        completion.setCompletionDate(date);
        return completion;
    }

    private void seedTransactions(User user, LocalDate today) {
        List<Transaction> transactions =
                List.of(
                        buildTx(
                                user,
                                "Monthly Sample Stipend",
                                "2400.00",
                                TransactionType.INCOME,
                                Category.SALARY,
                                today.minusDays(5)),
                        buildTx(
                                user,
                                "Side Workshop Project",
                                "450.00",
                                TransactionType.INCOME,
                                Category.FREELANCE,
                                today.minusDays(2)),
                        buildTx(
                                user,
                                "Fresh Produce & Groceries",
                                "118.50",
                                TransactionType.EXPENSE,
                                Category.GROCERIES,
                                today.minusDays(1)),
                        buildTx(
                                user,
                                "City Transit Pass",
                                "42.00",
                                TransactionType.EXPENSE,
                                Category.TRANSPORTATION,
                                today.minusDays(3)),
                        buildTx(
                                user,
                                "Coffee & Lunch Meetup",
                                "34.75",
                                TransactionType.EXPENSE,
                                Category.DINING_OUT,
                                today.minusDays(4)),
                        buildTx(
                                user,
                                "Internet & Utilities",
                                "78.20",
                                TransactionType.EXPENSE,
                                Category.UTILITIES,
                                today.minusDays(6)),
                        buildTx(
                                user,
                                "Emergency Buffer Transfer",
                                "250.00",
                                TransactionType.EXPENSE,
                                Category.SAVINGS,
                                today.minusDays(2)),
                        buildTx(
                                user,
                                "Weekly Groceries (Prior)",
                                "145.00",
                                TransactionType.EXPENSE,
                                Category.GROCERIES,
                                today.minusDays(9)),
                        buildTx(
                                user,
                                "Bookstore & Supplies",
                                "64.00",
                                TransactionType.EXPENSE,
                                Category.SHOPPING,
                                today.minusDays(10)),
                        buildTx(
                                user,
                                "Weekend Cinema",
                                "38.00",
                                TransactionType.EXPENSE,
                                Category.ENTERTAINMENT,
                                today.minusDays(12)));
        transactionRepository.saveAll(transactions);
    }

    private Transaction buildTx(
            User user,
            String description,
            String amount,
            TransactionType type,
            Category category,
            LocalDate date) {
        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setDescription(description);
        tx.setAmount(new BigDecimal(amount));
        tx.setType(type);
        tx.setCategory(category);
        tx.setTransactionDate(date);
        return tx;
    }

    private void seedWellness(User user, LocalDate today) {
        List<HealthMetric> entries =
                List.of(
                        buildWellness(
                                user,
                                HealthMetricType.WATER,
                                2.4,
                                "L",
                                today,
                                "Consistent hydration"),
                        buildWellness(
                                user, HealthMetricType.WATER, 2.1, "L", today.minusDays(1), null),
                        buildWellness(
                                user, HealthMetricType.WATER, 2.5, "L", today.minusDays(3), null),
                        buildWellness(
                                user, HealthMetricType.SLEEP, 7.5, "hrs", today, "Rested well"),
                        buildWellness(
                                user, HealthMetricType.SLEEP, 7.0, "hrs", today.minusDays(2), null),
                        buildWellness(
                                user, HealthMetricType.SLEEP, 8.0, "hrs", today.minusDays(4), null),
                        buildWellness(
                                user,
                                HealthMetricType.EXERCISE,
                                40.0,
                                "min",
                                today.minusDays(1),
                                "Brisk park walk"),
                        buildWellness(
                                user,
                                HealthMetricType.EXERCISE,
                                35.0,
                                "min",
                                today.minusDays(3),
                                "Mobility routine"),
                        buildWellness(
                                user,
                                HealthMetricType.EXERCISE,
                                45.0,
                                "min",
                                today.minusDays(5),
                                "Cycling"),
                        buildWellness(user, HealthMetricType.STEPS, 8600.0, "steps", today, null),
                        buildWellness(
                                user,
                                HealthMetricType.STEPS,
                                9200.0,
                                "steps",
                                today.minusDays(2),
                                null),
                        buildWellness(
                                user,
                                HealthMetricType.STEPS,
                                7800.0,
                                "steps",
                                today.minusDays(4),
                                null));
        healthMetricRepository.saveAll(entries);
    }

    private HealthMetric buildWellness(
            User user,
            HealthMetricType type,
            double value,
            String unit,
            LocalDate date,
            String notes) {
        HealthMetric metric = new HealthMetric();
        metric.setUser(user);
        metric.setType(type);
        metric.setValue(value);
        metric.setUnit(unit);
        metric.setDate(date);
        metric.setNotes(notes);
        return metric;
    }
}
