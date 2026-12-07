package com.reconcilitation.reconcilitation.model.services.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.reconcilitation.reconcilitation.model.interfaces.IReportExporter;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;
import com.reconcilitation.reconcilitation.model.RejectedRow;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;

/**
 * 
 * ExcelReportExporter is the implementation of IReportExporter contract to
 * export reconciliation reports in Excel format.
 * 
 */
public class ExcelReportExporter implements IReportExporter {

    static final String[] headers = {
            "Nursing assistant", "ID number", "Account", "Scheduled shifts", "Claimed shifts",
            "Scheduled value", "Claimed value", "Difference", "Novedad" };

    @Override
    public byte[] export(ReconciliationReport report) {
        try {
            // ! we use XSSFWorkbook to create an Excel workbook in .xlsx format.
            Workbook book = new XSSFWorkbook();
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            StylesForExcel styles = new StylesForExcel(book); // ! get the styles for the excel report
            writeStatements(book.createSheet("Reconciliation"), report, styles);
            writeRejectedRows(book.createSheet("Rejected schedule rows"), report, styles);

            // ! we write the workbook to the output stream and return the byte array.
            book.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not build the Excel report", e);
        }
    }

    /**
     * Writes the reconciliation statements to the specified sheet.
     * 
     * @param sheet  sheet to write the statements to
     * @param report the reconciliation report containing the statements
     * @param styles the cell styles to use for formatting
     */
    private void writeStatements(Sheet sheet, ReconciliationReport report, StylesForExcel styles) {
        header(sheet, headers, styles.header);

        int rowIndex = 1;
        for (ReconciliationStatementRecord statement : report.records()) {
            boolean problem = hasProblem(statement);
            CellStyle text = problem ? styles.errorText : styles.text;
            CellStyle money = problem ? styles.errorMoney : styles.money;

            // ! we create a new row for each statement and populate the cells with the
            // statement data.
            Row row = sheet.createRow(rowIndex++);
            cell(row, 0, statement.nurseName(), text);
            cell(row, 1, statement.id(), text);
            cell(row, 2, statement.accountNumber(), text);
            cell(row, 3, Integer.toString(statement.totalScheduledShifts()), text);
            cell(row, 4, Integer.toString(statement.totalClaimedShifts()), text);
            cell(row, 5, Long.toString(statement.totalScheduledValue()), money);
            cell(row, 6, Long.toString(statement.totalClaimedValue()), money);
            cell(row, 7, Long.toString(statement.totalDifferenceValue()), money);
            cell(row, 8, novedad(statement), text);
        }
    }

    /**
     * Writes the rejected rows to the specified sheet.
     * @param sheet
     * @param report
     * @param styles
     */
    private void writeRejectedRows(Sheet sheet, ReconciliationReport report, StylesForExcel styles) {
        String[] headers = { "CSV row", "Reason" };
        header(sheet, headers, styles.header);

        int rowIndex = 1;
        for (RejectedRow r : report.rejectedRows()) {
            Row row = sheet.createRow(rowIndex++);
            cell(row, 0, Long.toString(r.rowNumber()), styles.text);
            cell(row, 1, r.reason(), styles.text);
        }
    }

    /**
     * Determines if a reconciliation statement has a problem.
     * 
     * @param statement the reconciliation statement to check
     * @return true if the statement has a problem, false otherwise
     */
    static boolean hasProblem(ReconciliationStatementRecord statement) {
        return statement.totalDifferenceValue() != 0
                || statement.totalScheduledShifts() != statement.totalClaimedShifts();
    }

    /**
     * Generates a summary of the reconciliation statement's status.
     * 
     * @param statement the reconciliation statement to summarize
     * @return a string indicating the status of the statement
     */
    static String novedad(ReconciliationStatementRecord statement) {
        if (!hasProblem(statement)) {
            return "SIN NOVEDAD";
        }
        return "Revisar: cobrado " + statement.totalClaimedValue() + " (" + statement.totalClaimedShifts()
                + " turnos), programado " + statement.totalScheduledValue() + " (" + statement.totalScheduledShifts()
                + " turnos)";
    }

    /**
     * Creates the header row in the specified sheet.
     * 
     * @param sheet  the sheet to create the header in
     * @param titles the titles for the header cells
     * @param style  the cell style to apply to the header cells
     */
    private static void header(Sheet sheet, String[] titles, CellStyle style) {
        Row row = sheet.createRow(0);
        for (int i = 0; i < titles.length; i++) {
            cell(row, i, titles[i], style);
        }
    }

    /**
     * Creates a cell in the specified row with the given value and style.
     * 
     * @param row    the row to create the cell in
     * @param column the column to create the cell in
     * @param value  the value to set in the cell
     * @param style  the cell style to apply to the cell
     */
    private static void cell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

}
