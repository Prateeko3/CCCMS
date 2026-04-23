package com.cccms.scheduler;

import com.cccms.config.CourierRatesConfig;
import com.cccms.model.Branch;
import com.cccms.repository.BranchRepository;
import com.cccms.repository.ConsignmentRepository;
import com.cccms.service.DispatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DispatchScheduler {

    private final DispatchService dispatchService;
    private final BranchRepository branchRepository;
    private final ConsignmentRepository consignmentRepository;
    private final CourierRatesConfig ratesConfig;

    /**
     * Runs every 30 minutes to check if any branch has accumulated
     * enough consignments (500 m³) for a destination to trigger auto-dispatch.
     */
    @Scheduled(fixedDelayString = "${courier.scheduler.auto-dispatch-interval-ms:1800000}")
    public void autoDispatchCheck() {
        log.info("Running auto-dispatch check...");
        List<Branch> branches = branchRepository.findAll();

        for (Branch source : branches) {
            for (Branch destination : branches) {
                if (source.getId().equals(destination.getId())) continue;

                try {
                    Double volume = consignmentRepository
                            .getTotalVolumeAtBranchForDestination(source.getId(), destination.getId());

                    if (volume >= ratesConfig.getAutoDispatchVolumeThreshold()) {
                        log.info("Auto-dispatch: {} m³ at {} for destination {}",
                                volume, source.getCity(), destination.getCity());
                        dispatchService.checkAndAutoDispatch(source.getId(), destination.getId());
                    }
                } catch (Exception e) {
                    log.warn("Auto-dispatch check failed for {} -> {}: {}",
                            source.getCity(), destination.getCity(), e.getMessage());
                }
            }
        }
    }

    /**
     * Runs every hour to check for consignments that have been
     * waiting more than 3 days and forward them to a closer branch.
     */
    @Scheduled(fixedDelayString = "${courier.scheduler.forwarding-interval-ms:3600000}")
    public void forwardDelayedConsignments() {
        log.info("Running delayed consignment forwarding check...");
        try {
            dispatchService.forwardDelayedConsignments();
        } catch (Exception e) {
            log.error("Error forwarding delayed consignments: {}", e.getMessage(), e);
        }
    }
}
