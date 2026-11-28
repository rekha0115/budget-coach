package com.bp.bp.controller;

import com.bp.bp.dto.GoalRequest;
import com.bp.bp.dto.GoalResponse;
import com.bp.bp.service.GoalService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping
    public GoalResponse create(@RequestParam Long userId, @RequestBody GoalRequest request) {
        return goalService.create(userId, request);
    }

    @GetMapping
    public List<GoalResponse> list(@RequestParam Long userId) {
        return goalService.list(userId);
    }

    @PutMapping("/{id}")
    public GoalResponse update(@PathVariable Long id, @RequestParam Long userId, @RequestBody GoalRequest request) {
        return goalService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, @RequestParam Long userId) {
        goalService.delete(userId, id);
    }
}