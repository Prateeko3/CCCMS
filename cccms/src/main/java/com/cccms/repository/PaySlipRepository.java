package com.cccms.repository;

import com.cccms.model.PaySlip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaySlipRepository extends JpaRepository<PaySlip, Long> {

    List<PaySlip> findByEmployeeId(Long employeeId);

    List<PaySlip> findByBranchIdAndPayMonth(Long branchId, String payMonth);

    Optional<PaySlip> findByEmployeeIdAndPayMonth(Long employeeId, String payMonth);

    List<PaySlip> findByPayMonthAndIsCreditedFalse(String payMonth);

    @Query("SELECT COALESCE(SUM(p.netSalary), 0) FROM PaySlip p " +
           "WHERE p.branch.id = :branchId AND p.payMonth = :payMonth")
    Double getTotalSalaryByBranchAndMonth(@Param("branchId") Long branchId,
                                          @Param("payMonth") String payMonth);

    @Query("SELECT COALESCE(SUM(p.netSalary), 0) FROM PaySlip p WHERE p.payMonth = :payMonth")
    Double getTotalSalaryByMonth(@Param("payMonth") String payMonth);
}
