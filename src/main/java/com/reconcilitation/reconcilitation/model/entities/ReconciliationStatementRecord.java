package com.reconcilitation.reconcilitation.model.entities;

import java.util.List;

public record ReconciliationStatementRecord(
        String nurseName,
        String id,
        String accountNumber,
        int totalScheduledShifts,
        int totalClaimedShifts,
        long totalClaimedValue,
        long totalScheduledValue,
        long totalDifferenceValue,
        String notes) {
}
