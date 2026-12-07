package com.reconcilitation.reconcilitation.model.entities;

import java.util.List;

/**
 * ReconciliationStatementRecord represents a record of a reconciliation
 * statement, including
 * details about the nurse, their ID, account number, and the total number of
 * scheduled
 * and claimed shifts, along with the total values for each.
 * 
 * @param nurseName
 * @param id
 * @param accountNumber
 * @param totalScheduledShifts
 * @param totalClaimedShifts
 * @param totalClaimedValue
 * @param totalScheduledValue
 * @param totalDifferenceValue
 * @param notes
 */
public record ReconciliationStatementRecord(
                String nurseName,
                String id,
                String accountNumber,
                int totalScheduledShifts,
                int totalClaimedShifts,
                long totalClaimedValue,
                long totalScheduledValue,
                long totalDifferenceValue) {
}
