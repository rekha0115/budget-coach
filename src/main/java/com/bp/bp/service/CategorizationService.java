package com.bp.bp.service;

import com.bp.bp.model.Category;
import com.bp.bp.model.MerchantMapping;
import com.bp.bp.model.User;
import com.bp.bp.repository.CategoryRepository;
import com.bp.bp.repository.MerchantMappingRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class CategorizationService {

    private static final Map<String, String> RULES = new LinkedHashMap<>();

    static {
        RULES.put("SWIGGY", "Food");
        RULES.put("ZOMATO", "Food");
        RULES.put("CANTEEN", "Food");
        RULES.put("BIGBASKET", "Food");
        RULES.put("GROCER", "Food");
        RULES.put("UBER", "Travel");
        RULES.put("OLA", "Travel");
        RULES.put("RAPIDO", "Travel");
        RULES.put("METRO", "Travel");
        RULES.put("AMAZON", "Shopping");
        RULES.put("MYNTRA", "Shopping");
        RULES.put("FLIPKART", "Shopping");
        RULES.put("NETFLIX", "Bills");
        RULES.put("SPOTIFY", "Bills");
        RULES.put("RECHARGE", "Bills");
        RULES.put("PHARMACY", "Health");
        RULES.put("HOSPITAL", "Health");
        RULES.put("BOOK", "Education");
    }

    private final MerchantMappingRepository mappingRepository;
    private final CategoryRepository categoryRepository;

    public CategorizationService(MerchantMappingRepository mappingRepository,
                                 CategoryRepository categoryRepository) {
        this.mappingRepository = mappingRepository;
        this.categoryRepository = categoryRepository;
    }

    // "SWIGGY ORDER 8841" -> "SWIGGY ORDER"
    public static String normalize(String description) {
        if (description == null) {
            return "";
        }
        return description.toUpperCase().replaceAll("[^A-Z ]", " ").replaceAll("\\s+", " ").trim();
    }

    public Optional<Category> suggest(Long userId, String description) {
        String merchant = normalize(description);
        Optional<MerchantMapping> learned = mappingRepository.findByUserIdAndMerchant(userId, merchant);
        if (learned.isPresent()) {
            return Optional.of(learned.get().getCategory());
        }
        for (Map.Entry<String, String> rule : RULES.entrySet()) {
            if (merchant.contains(rule.getKey())) {
                return categoryRepository.findByName(rule.getValue());
            }
        }
        return Optional.empty();
    }

    public void remember(User user, String description, Category category) {
        String merchant = normalize(description);
        if (merchant.isEmpty()) {
            return;
        }
        MerchantMapping mapping = mappingRepository
                .findByUserIdAndMerchant(user.getId(), merchant)
                .orElseGet(MerchantMapping::new);
        mapping.setUser(user);
        mapping.setMerchant(merchant);
        mapping.setCategory(category);
        mappingRepository.save(mapping);
    }
}