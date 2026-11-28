package com.bp.bp.dto;

import java.math.BigDecimal;

public record GoalResponse(Long id, String title, BigDecimal targetAmount, BigDecimal monthlyAmount) {}