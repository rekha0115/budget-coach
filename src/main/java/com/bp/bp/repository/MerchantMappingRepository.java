package com.bp.bp.repository;

import com.bp.bp.model.MerchantMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantMappingRepository extends JpaRepository<MerchantMapping, Long> {
    Optional<MerchantMapping> findByUserIdAndMerchant(Long userId, String merchant);
}