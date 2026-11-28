package com.bp.bp.controller;

import com.bp.bp.dto.IncomeRequest;
import com.bp.bp.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/{id}/income")
    public IncomeRequest setIncome(@PathVariable Long id, @RequestBody IncomeRequest request) {
        return userService.setIncome(id, request);
    }
}