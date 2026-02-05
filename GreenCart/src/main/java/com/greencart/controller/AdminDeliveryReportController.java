package com.greencart.controller;

import com.greencart.model.DeliveryJob;
import com.greencart.service.CarbonCalculationService;
import com.greencart.service.DeliveryJobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDeliveryReportController {

    private final DeliveryJobService deliveryJobService;
    private final CarbonCalculationService carbonService;

    public AdminDeliveryReportController(DeliveryJobService deliveryJobService,
                                        CarbonCalculationService carbonService) {
        this.deliveryJobService = deliveryJobService;
        this.carbonService = carbonService;
    }

    /**
     * Story 3.2: Admin Delivery Report
     * Compare estimated vs actual carbon footprint
     */
    @GetMapping("/delivery-report")
    public String deliveryReport(Model model) {
        List<DeliveryJob> allJobs = deliveryJobService.getAllJobs();
        List<DeliveryJob> completedJobs = allJobs.stream()
                .filter(DeliveryJob::isCompleted)
                .toList();

        // Calculate statistics
        int totalJobs = allJobs.size();
        int completedJobsCount = completedJobs.size();
        int jobsWithActualData = (int) completedJobs.stream()
                .filter(DeliveryJob::hasActualData)
                .count();

        BigDecimal totalEstimatedCarbon = completedJobs.stream()
                .map(DeliveryJob::getEstimatedCarbon)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalActualCarbon = completedJobs.stream()
                .filter(DeliveryJob::hasActualData)
                .map(DeliveryJob::getActualCarbon)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalEstimatedDistance = completedJobs.stream()
                .map(DeliveryJob::getEstimatedDistance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalActualDistance = completedJobs.stream()
                .filter(DeliveryJob::hasActualData)
                .map(DeliveryJob::getActualDistance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate accuracy percentage
        double accuracyPercentage = 0.0;
        if (totalActualCarbon.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal difference = totalEstimatedCarbon.subtract(totalActualCarbon).abs();
            BigDecimal accuracyDecimal = BigDecimal.ONE.subtract(
                difference.divide(totalActualCarbon, 4, BigDecimal.ROUND_HALF_UP)
            );
            accuracyPercentage = accuracyDecimal.multiply(BigDecimal.valueOf(100)).doubleValue();
        }

        model.addAttribute("allJobs", allJobs);
        model.addAttribute("completedJobs", completedJobs);
        model.addAttribute("totalJobs", totalJobs);
        model.addAttribute("completedJobsCount", completedJobsCount);
        model.addAttribute("jobsWithActualData", jobsWithActualData);
        model.addAttribute("totalEstimatedCarbon", carbonService.formatCarbon(totalEstimatedCarbon));
        model.addAttribute("totalActualCarbon", carbonService.formatCarbon(totalActualCarbon));
        model.addAttribute("totalEstimatedDistance", totalEstimatedDistance);
        model.addAttribute("totalActualDistance", totalActualDistance);
        model.addAttribute("accuracyPercentage", String.format("%.1f", accuracyPercentage));

        return "admin/delivery-report";
    }
}
