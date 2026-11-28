package com.bp.bp.service;

import com.bp.bp.dto.TransactionResponse;
import com.bp.bp.model.Category;
import com.bp.bp.model.Transaction;
import com.bp.bp.repository.CategoryRepository;
import com.bp.bp.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final CategorizationService categorizationService;

    public TransactionService(TransactionRepository transactionRepository,
                              CategoryRepository categoryRepository,
                              CategorizationService categorizationService) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.categorizationService = categorizationService;
    }

    public List<TransactionResponse> list(Long userId, Boolean categorized) {
        List<Transaction> rows = (categorized == null)
                ? transactionRepository.findByUserIdOrderByDateAscIdAsc(userId)
                : transactionRepository.findByUserIdAndCategorizedOrderByDateAscIdAsc(userId, categorized);
        return rows.stream().map(t -> toResponse(userId, t)).toList();
    }

    @Transactional
    public TransactionResponse categorize(Long userId, Long transactionId, Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("categoryId is required");
        }
        Transaction t = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        t.setCategory(category);
        t.setCategorized(true);
        transactionRepository.save(t);
        categorizationService.remember(t.getUser(), t.getDescription(), category);
        return toResponse(userId, t);
    }

    private TransactionResponse toResponse(Long userId, Transaction t) {
        Long suggestedId = null;
        String suggestedName = null;
        if (!t.isCategorized()) {
            Optional<Category> suggestion = categorizationService.suggest(userId, t.getDescription());
            if (suggestion.isPresent()) {
                suggestedId = suggestion.get().getId();
                suggestedName = suggestion.get().getName();
            }
        }
        return new TransactionResponse(
                t.getId(), t.getDate(), t.getDescription(), t.getAmount(),
                t.isCategorized(),
                t.getCategory() == null ? null : t.getCategory().getName(),
                suggestedId, suggestedName);
    }
}