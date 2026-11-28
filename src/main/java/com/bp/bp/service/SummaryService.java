package com.bp.bp.service;

import com.bp.bp.dto.CategoryTotal;
import com.bp.bp.dto.MonthlySummaryResponse;
import com.bp.bp.model.Goal;
import com.bp.bp.model.User;
import com.bp.bp.repository.GoalRepository;
import com.bp.bp.repository.TransactionRepository;
import com.bp.bp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class SummaryService {

    private final UserRepository userRepository;
    private final GoalRepository goalRepository;
    private final TransactionRepository transactionRepository;

    public SummaryService(UserRepository userRepository,
                          GoalRepository goalRepository,
                          TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.goalRepository = goalRepository;
        this.transactionRepository = transactionRepository;
    }

    public MonthlySummaryResponse summary(Long userId, String month) {
        YearMonth ym;
        try {
            ym = YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Month must look like 2026-10");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        BigDecimal income = user.getMonthlyIncome() == null ? BigDecimal.ZERO : user.getMonthlyIncome();
        BigDecimal goalsTotal = goalRepository.findByUserId(userId).stream()
                .map(Goal::getMonthlyAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = transactionRepository.totalSpent(userId, start, end);

        List<CategoryTotal> byCategory = transactionRepository.sumByCategory(userId, start, end).stream()
                .map(row -> new CategoryTotal((String) row[0], (BigDecimal) row[1]))
                .toList();
        BigDecimal categorized = byCategory.stream()
                .map(CategoryTotal::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remaining = income.subtract(goalsTotal).subtract(spent);
        BigDecimal uncategorized = spent.subtract(categorized);

        return new MonthlySummaryResponse(month, income, goalsTotal, spent, remaining, uncategorized, byCategory);
    }
}