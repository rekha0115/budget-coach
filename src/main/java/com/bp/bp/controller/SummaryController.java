package com.bp.bp.controller;

import com.bp.bp.dto.MonthlySummaryResponse;
import com.bp.bp.service.SummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping
    public MonthlySummaryResponse summary(@RequestParam Long userId, @RequestParam String month) {
        return summaryService.summary(userId, month);
    }
}