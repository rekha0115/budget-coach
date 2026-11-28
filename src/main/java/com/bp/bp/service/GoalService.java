package com.bp.bp.service;

import com.bp.bp.dto.GoalRequest;
import com.bp.bp.dto.GoalResponse;
import com.bp.bp.model.Goal;
import com.bp.bp.model.User;
import com.bp.bp.repository.GoalRepository;
import com.bp.bp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public GoalService(GoalRepository goalRepository, UserRepository userRepository) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
    }

    public GoalResponse create(Long userId, GoalRequest request) {
        validate(request);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Goal goal = new Goal();
        goal.setUser(user);
        apply(goal, request);
        return toResponse(goalRepository.save(goal));
    }

    public List<GoalResponse> list(Long userId) {
        return goalRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public GoalResponse update(Long userId, Long goalId, GoalRequest request) {
        validate(request);
        Goal goal = goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        apply(goal, request);
        return toResponse(goalRepository.save(goal));
    }

    public void delete(Long userId, Long goalId) {
        Goal goal = goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        goalRepository.delete(goal);
    }

    private void validate(GoalRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("Goal title is required");
        }
        if (request.monthlyAmount() == null || request.monthlyAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly amount must be greater than 0");
        }
        if (request.targetAmount() != null && request.targetAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Target amount must be greater than 0");
        }
    }

    private void apply(Goal goal, GoalRequest request) {
        goal.setTitle(request.title());
        goal.setTargetAmount(request.targetAmount());
        goal.setMonthlyAmount(request.monthlyAmount());
    }

    private GoalResponse toResponse(Goal goal) {
        return new GoalResponse(goal.getId(), goal.getTitle(), goal.getTargetAmount(), goal.getMonthlyAmount());
    }
}