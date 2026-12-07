package com.reconcilitation.reconcilitation.model.interfaces;

import java.io.InputStream;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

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
     * @param scheduleCsv the schedule CSV file as an InputStream
     * @param statements the list of billing statement files as MultipartFile
     */
    ReconciliationReport reconcile(InputStream scheduleCsv, List<MultipartFile> statements);
}