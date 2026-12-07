package com.reconcilitation.reconcilitation.controllers.dto;

import java.util.List;

/**
 * 
 * ReconciliationResponse is a data transfer object (DTO)
 * that encapsulates the results of a reconciliation process.
 * 
 * @param statements   A list of reconciliation statement responses.
 * @param rejectedRows A list of rejected row responses.
 */
public record ReconciliationResponse(
                List<ReconciliationStatementResponse> statements,
                List<RejectedRowResponse> rejectedRows) {

        public static record ReconciliationStatementResponse(
                        String nurseName,
                        String idNumber,
                        String accountNumber,
                        int totalScheduledShifts,
                        int totalClaimedShifts,
                        long totalClaimedValue,
                        long totalScheduledValue,
                        long totalDifferenceValue) {
        }

        public static record RejectedRowResponse(long rowNumber, String reason) {
        }
}
