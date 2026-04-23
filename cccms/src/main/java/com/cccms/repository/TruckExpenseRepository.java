package com.cccms.repository;

import com.cccms.model.TruckExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TruckExpenseRepository extends JpaRepository<TruckExpense, Long> {

    List<TruckExpense> findByTruckId(Long truckId);

    List<TruckExpense> findByTruckIdAndDateBetween(Long truckId, LocalDate start, LocalDate end);

    List<TruckExpense> findByBranchId(Long branchId);
}
