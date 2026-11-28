package com.bp.bp.dto;

import java.math.BigDecimal;

public record GoalRequest(String title, BigDecimal targetAmount, BigDecimal monthlyAmount) {}