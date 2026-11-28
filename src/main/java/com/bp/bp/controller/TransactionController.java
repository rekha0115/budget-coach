package com.bp.bp.controller;

import com.bp.bp.dto.CategorizeRequest;
import com.bp.bp.dto.TransactionResponse;
import com.bp.bp.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponse> list(@RequestParam Long userId,
                                          @RequestParam(required = false) Boolean categorized) {
        return transactionService.list(userId, categorized);
    }

    @PutMapping("/{id}/category")
    public TransactionResponse categorize(@PathVariable Long id,
                                          @RequestParam Long userId,
                                          @RequestBody CategorizeRequest request) {
        return transactionService.categorize(userId, id, request.categoryId());
    }
}