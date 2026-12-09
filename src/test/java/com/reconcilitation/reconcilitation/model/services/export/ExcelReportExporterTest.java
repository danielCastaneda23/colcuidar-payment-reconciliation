package com.reconcilitation.reconcilitation.model.services.export;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.reconcilitation.reconcilitation.model.RejectedRow;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

/**
 * ExcelReportExporterTest is a test class for the excel file generated for
 * operation's team
 */
class ExcelReportExporterTest {

    private final ExcelReportExporter exporter = new ExcelReportExporter();

    /**
     * method to recreate a ReconciliationStatementRecord for testing purposes.
     * @param claimedShifts
     * @param claimedValue
     * @return
     */
    private static ReconciliationStatementRecord record(int claimedShifts, long claimedValue) {
        return new ReconciliationStatementRecord("PEREZ ANA", "344324", "3243",
                2, claimedShifts, claimedValue, 190000, claimedValue - 190000);
    }

    /**
     * method to export a ReconciliationReport to an Excel workbook for testing purposes.
     * @param report
     * @return
     * @throws IOException
     */
    private Workbook export(ReconciliationReport report) throws IOException {
        return new XSSFWorkbook(new ByteArrayInputStream(exporter.export(report)));
    }

    /**
     * Test method that verifies that the Excel report is generated correctly with statements and rejected rows.
     * @throws IOException
     */
    @Test
    void validateExcelRowOfStatement() throws IOException {
        // we create a ReconciliationReport with one statement and one rejected row
        Workbook book = export(new ReconciliationReport(
                List.of(record(2, 190000)), List.of(new RejectedRow(5, "no shift"))));

        //get first row to validate the values of the statement
        Row statement = book.getSheet("Reconciliation").getRow(1);
        assertEquals("PEREZ ANA", statement.getCell(0).getStringCellValue());
        assertEquals("190000", statement.getCell(6).getStringCellValue());
        assertEquals("SIN NOVEDAD", statement.getCell(8).getStringCellValue());

        Row rejected = book.getSheet("Rejected schedule rows").getRow(1);
        assertEquals("5", rejected.getCell(0).getStringCellValue());
        assertEquals("no shift", rejected.getCell(1).getStringCellValue());
    }

    /**
     * Test method that verifies that the Excel report flags statements with differences correctly.
     */
    @Test
    void flagsStatementWithDifference() {
        // we create a ReconciliationReport with one statement that has a difference
        assertEquals("Revisar: cobrado 200000 (1 turnos), programado 190000 (2 turnos)",
                ExcelReportExporter.novedad(record(1, 200000)));
    }

    /**
     * Test method that verifies that the Excel report is generated even though there are no statements or rejected rows.
     * @throws IOException
     */
    @Test
    void writesOnlyHeadersForEmptyReport() throws IOException {
        Workbook book = export(new ReconciliationReport(List.of(), List.of()));

        assertEquals(0, book.getSheet("Reconciliation").getLastRowNum());
        assertEquals("Nursing assistant", book.getSheet("Reconciliation").getRow(0).getCell(0).getStringCellValue());
        assertEquals(0, book.getSheet("Rejected schedule rows").getLastRowNum());
    }
}
