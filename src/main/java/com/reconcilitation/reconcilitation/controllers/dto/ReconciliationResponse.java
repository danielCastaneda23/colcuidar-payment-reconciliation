package com.reconcilitation.reconcilitation.controllers.dto;

import java.util.List;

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
