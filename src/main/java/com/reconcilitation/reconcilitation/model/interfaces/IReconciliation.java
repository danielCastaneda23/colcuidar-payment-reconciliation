package com.reconcilitation.reconcilitation.model.interfaces;

import java.io.InputStream;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;

/**
 * Reconciliation contract interface to handle the reconcilliation process.
 * IReconciliation
 */
public interface IReconciliation {
    /**
     * reconcile method is the main entry point to handle the reconcilliation
     * process.
     * It takes the schedule CSV and the list of billing statements
     * as input and performs the reconciliation
     * 
     * @param scheduleCsv
     * @param statements
     */
    List<ReconciliationStatementRecord> reconcile(InputStream scheduleCsv, List<MultipartFile> statements);
}