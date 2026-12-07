package com.reconcilitation.reconcilitation.model.services.export;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * StylesForExcel is a utility class that defines various cell styles for
 * formatting Excel reports.
 */
public final class StylesForExcel {
    final CellStyle header;
    final CellStyle text;
    final CellStyle money;
    final CellStyle errorText;
    final CellStyle errorMoney;

    /**
     * Initializes the StylesForExcel with the specified workbook,
     * creating cell styles for headers, text, money, and error formatting.
     * 
     * @param book the workbook to create styles for
     */
    public StylesForExcel(Workbook book) {
        Font bold = book.createFont();
        bold.setBold(true);
        short moneyFormat = book.createDataFormat().getFormat("$#,##0.00");

        header = book.createCellStyle();
        header.setFont(bold);

        text = book.createCellStyle();

        money = book.createCellStyle();
        money.setDataFormat(moneyFormat);

        errorText = filled(book, IndexedColors.RED);

        errorMoney = filled(book, IndexedColors.RED);
        errorMoney.setDataFormat(moneyFormat);
    }

    /**
     * Creates a filled cell style with the specified color.
     * @param book the workbook to create the style for
     * @param color the color to fill the cell with
     * @return the created cell style
     */
    private static CellStyle filled(Workbook book, IndexedColors color) {
        CellStyle style = book.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

}
