package com.reconcilitation.reconcilitation.model.entities;

import java.time.LocalDate;
import java.util.List;

public record BillingStatement(
        String nurseName,
        String idNumber,
        String accountNumber,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<ClaimedTurn> turns,
        Long claimedTotal,
        String notes) {

    public long calculatedTotal() {
        return claimedTotal == null ? 0 : claimedTotal;
    }

    public int totalClaimedShifts() {
        return turns.size();
    }
}
