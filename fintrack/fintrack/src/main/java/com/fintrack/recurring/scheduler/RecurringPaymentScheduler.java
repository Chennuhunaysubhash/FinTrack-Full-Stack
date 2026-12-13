package com.fintrack.recurring.scheduler;

import com.fintrack.recurring.service.RecurringPaymentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class RecurringPaymentScheduler {

    private final RecurringPaymentService recurringPaymentService;

    public RecurringPaymentScheduler(RecurringPaymentService recurringPaymentService) {
        this.recurringPaymentService = recurringPaymentService;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void processDueRecurringPayments() {
        recurringPaymentService.processDuePayments(LocalDate.now());
    }
}
