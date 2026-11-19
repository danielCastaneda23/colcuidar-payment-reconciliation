package com.reconcilitation.reconcilitation.model;

import java.time.LocalDate;
import java.util.List;

public record BillingStatement(
        NursingAssistant nurseName,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<ClaimedTurn> turns,
        Long claimedTotal,
        String notes) {

    public long calculatedTotal() {
        return turns.stream()
                .filter(t -> t.value() != null)
                .mapToLong(ClaimedTurn::value)
                .sum();
    }
}
