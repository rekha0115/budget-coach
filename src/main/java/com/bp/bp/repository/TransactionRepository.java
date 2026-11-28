package com.bp.bp.repository;

import com.bp.bp.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByDateAscIdAsc(Long userId);
    List<Transaction> findByUserIdAndCategorizedOrderByDateAscIdAsc(Long userId, boolean categorized);
    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t "
            + "where t.user.id = :userId and t.date between :start and :end")
    BigDecimal totalSpent(@Param("userId") Long userId,
                          @Param("start") LocalDate start,
                          @Param("end") LocalDate end);

    @Query("select t.category.name, sum(t.amount) from Transaction t "
            + "where t.user.id = :userId and t.categorized = true and t.date between :start and :end "
            + "group by t.category.name order by sum(t.amount) desc")
    List<Object[]> sumByCategory(@Param("userId") Long userId,
                                 @Param("start") LocalDate start,
                                 @Param("end") LocalDate end);
}