package com.cccms.repository;

import com.cccms.model.Payment;
import com.cccms.model.PaymentCategory;
import com.cccms.model.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByType(PaymentType type);

    List<Payment> findByCategory(PaymentCategory category);

    List<Payment> findByBranchId(Long branchId);

    List<Payment> findByDateBetween(LocalDate start, LocalDate end);

    List<Payment> findByBranchIdAndDateBetween(Long branchId, LocalDate start, LocalDate end);

    // Total receipts in a period
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.type = 'RECEIPT' AND p.date BETWEEN :start AND :end")
    Double getTotalReceipts(@Param("start") LocalDate start, @Param("end") LocalDate end);

    // Total expenses in a period
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.type = 'EXPENSE' AND p.date BETWEEN :start AND :end")
    Double getTotalExpenses(@Param("start") LocalDate start, @Param("end") LocalDate end);

    // Branch-wise revenue
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.type = 'RECEIPT' AND p.branch.id = :branchId " +
           "AND p.date BETWEEN :start AND :end")
    Double getBranchRevenue(@Param("branchId") Long branchId,
                            @Param("start") LocalDate start,
                            @Param("end") LocalDate end);

    // Branch-wise expenses
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.type = 'EXPENSE' AND p.branch.id = :branchId " +
           "AND p.date BETWEEN :start AND :end")
    Double getBranchExpenses(@Param("branchId") Long branchId,
                             @Param("start") LocalDate start,
                             @Param("end") LocalDate end);

    // Category-wise expense
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.category = :category AND p.date BETWEEN :start AND :end")
    Double getTotalByCategory(@Param("category") PaymentCategory category,
                              @Param("start") LocalDate start,
                              @Param("end") LocalDate end);
}
