package com.reconcilitation.reconcilitation.model.interfaces;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

/**
 * 
 * IReportExporter is the interface for exporting reconciliation reports.
 */
public interface IReportExporter {

   /**
    * Exports the given ReconciliationReport to a byte array.
    * @param report the reconciliation report to export
    * @return the exported report as a byte array
    */
    byte[] export(ReconciliationReport report);
}