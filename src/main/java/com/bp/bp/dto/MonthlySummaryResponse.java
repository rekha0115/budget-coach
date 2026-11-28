package com.bp.bp.dto;

import java.math.BigDecimal;
import java.util.List;

public record MonthlySummaryResponse(
        String month,
        BigDecimal income,
        BigDecimal goalsTotal,
        BigDecimal spent,
        BigDecimal remaining,
        BigDecimal uncategorized,
        List<CategoryTotal> byCategory) {}