package com.cccms.scheduler;

import com.cccms.model.Branch;
import com.cccms.repository.BranchRepository;
import com.cccms.service.PayrollService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PayrollScheduler {

    private final PayrollService payrollService;
    private final BranchRepository branchRepository;

    /**
     * Runs on the last day of each month at 10 PM to generate pay slips
     * and credit salaries automatically.
     * Cron: second minute hour day-of-month month day-of-week
     * "L" = last day of month
     */
    @Scheduled(cron = "${courier.scheduler.payroll-cron:0 0 22 28-31 * *}")
    public void monthlyPayroll() {
        YearMonth currentMonth = YearMonth.now();

        // Only run on the actual last day of the month
        if (java.time.LocalDate.now().getDayOfMonth() != currentMonth.lengthOfMonth()) {
            return;
        }

        log.info("Running monthly payroll for {}", currentMonth);

        List<Branch> branches = branchRepository.findAll();
        for (Branch branch : branches) {
            try {
                log.info("Generating pay slips for branch: {}", branch.getCity());
                payrollService.generatePaySlips(branch.getId(), currentMonth);
            } catch (Exception e) {
                log.error("Failed to generate pay slips for branch {}: {}",
                        branch.getCity(), e.getMessage(), e);
            }
        }

        // Credit all salaries
        try {
            int credited = payrollService.creditSalaries(currentMonth);
            log.info("Credited salaries for {} employees", credited);
        } catch (Exception e) {
            log.error("Failed to credit salaries: {}", e.getMessage(), e);
        }
    }
}
