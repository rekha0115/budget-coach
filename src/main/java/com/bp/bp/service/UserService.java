package com.bp.bp.service;

import com.bp.bp.dto.IncomeRequest;
import com.bp.bp.model.User;
import com.bp.bp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public IncomeRequest setIncome(Long userId, IncomeRequest request) {
        if (request.monthlyIncome() == null || request.monthlyIncome().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Monthly income must be 0 or more");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setMonthlyIncome(request.monthlyIncome());
        userRepository.save(user);
        return new IncomeRequest(user.getMonthlyIncome());
    }
}