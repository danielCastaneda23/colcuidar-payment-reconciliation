package com.reconcilitation.reconcilitation.model.results;

import java.util.List;

import com.reconcilitation.reconcilitation.model.RejectedRow;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;

/**
 * 
 * ReconciliationReport represents the result of a reconciliation process,
 * including a list of reconciliation statement records and any rejected rows.
 * 
 * @param records the list of reconciliation statement records
 * @param rejectedRows the list of rejected rows from the csv file.
 */
public record ReconciliationReport(
        List<ReconciliationStatementRecord> records,
        List<RejectedRow> rejectedRows) {
}