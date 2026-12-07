package com.reconcilitation.reconcilitation.model.entities;

import java.time.LocalDate;
import java.util.List;

/**
 * 
 * BillingStatement represents a billing statement for a nurse, including
 * details about the nurse, the billing period, claimed turns, and total claimed
 * value.
 * 
 * @param nurseName
 * @param idNumber
 * @param accountNumber
 * @param periodStart
 * @param periodEnd
 * @param turns
 * @param claimedTotal
 * @param notes
 */
public record BillingStatement(
        String nurseName,
        String idNumber,
        String accountNumber,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<ClaimedTurn> turns,
        Long claimedTotal) {

    /**
     * Validates the claimedTotal attirbute and returns 0 if it is null, otherwise
     * returns the claimedTotal value.
     * 
     * @return claimedTotal value or 0 if it is null.
     */
    public long calculatedTotal() {
        return claimedTotal == null ? 0 : claimedTotal;
    }

    /**
     * Calculates the total number of claimed shifts based on the size of the turns
     * list.
     * 
     * @return the total number of claimed shifts.
     */
    public int totalClaimedShifts() {
        return turns.size();
    }
}
