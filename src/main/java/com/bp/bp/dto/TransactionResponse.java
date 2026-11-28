package com.bp.bp.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        LocalDate date,
        String description,
        BigDecimal amount,
        boolean categorized,
        String category,
        Long suggestedCategoryId,
        String suggestedCategory) {}