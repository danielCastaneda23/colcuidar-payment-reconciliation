package com.reconcilitation.reconcilitation.model.results;

import java.util.List;

import com.reconcilitation.reconcilitation.model.RejectedRow;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;

public record ReconciliationReport(
        List<ReconciliationStatementRecord> records,
        List<RejectedRow> rejectedRows
    ) {
}