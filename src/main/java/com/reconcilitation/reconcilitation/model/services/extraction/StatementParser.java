package com.reconcilitation.reconcilitation.model.services.extraction;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reconcilitation.reconcilitation.model.entities.BillingStatement;
import com.reconcilitation.reconcilitation.model.entities.ClaimedTurn;
import com.reconcilitation.reconcilitation.model.enums.Shift;

/**
 * 
 * StatementParser is a utility class that provides methods to parse JSON
 * strings into BillingStatement objects.
 * It uses the Jackson library for JSON processing and handles the conversion of
 * extracted data into the appropriate
 * types, such as LocalDate and Shift.
 */
public class StatementParser {

    // mapper to convert JSON (javascript object notation) to java objects
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * 
     * ExtractedTurn is a private record that represents a turn extracted from the
     * JSON
     * 
     * @param date  the date of the turn in string format
     * @param shift the shift type of the turn in string format
     */
    private record ExtractedTurn(String date, String shift) {
    }

    /**
     * 
     * ExtractedStatement is a private record that represents a billing statement
     * extracted from the JSON
     * 
     * @param nurseName     the name of the nurse
     * @param idNumber      the ID number of the nurse
     * @param accountNumber the account number of the nurse
     * @param periodStart   the start date of the billing period
     * @param periodEnd     the end date of the billing period
     * @param claimedTotal  the total amount claimed
     * @param notes         any additional notes
     * @param turns         the list of claimed turns
     */
    private record ExtractedStatement(String nurseName, String idNumber, String accountNumber, String periodStart,
            String periodEnd, Long claimedTotal, List<ExtractedTurn> turns) {
    }

    /**
     * Converts an ExtractedTurn to a ClaimedTurn.
     * 
     * @param t the extracted turn
     * @return the claimed turn
     */
    private static ClaimedTurn toTurn(ExtractedTurn t) {
        return new ClaimedTurn(toDate(t.date()), toShift(t.shift()));
    }

    /**
     * It parses a JSON string representing a billing statement and converts it into
     * a BillingStatement object.
     * It handles any JSON processing exceptions and throws an IllegalStateException
     * if the JSON is invalid
     * 
     * @param json the JSON string to parse
     * @return the BillingStatement object created from the JSON string
     * @throws IllegalStateException if the JSON is invalid or cannot be processed
     */
    public static BillingStatement parse(String json) {
        try {
            ExtractedStatement e = MAPPER.readValue(json, ExtractedStatement.class);
            List<ClaimedTurn> turns = e.turns() == null
                    ? List.of()
                    : e.turns().stream().map(StatementParser::toTurn).toList();
            return new BillingStatement(
                    e.nurseName(),
                    e.idNumber(),
                    e.accountNumber(),
                    toDate(e.periodStart()),
                    toDate(e.periodEnd()),
                    turns,
                    e.claimedTotal());

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("The model returned invalid JSON", ex);
        }
    }

    /**
     * Converts a date string in the format "yyyy-MM-dd" to a LocalDate object.
     * 
     * @param date
     * @return
     */
    private static LocalDate toDate(String date) {
        return date == null ? null : LocalDate.parse(date);
    }

    /**
     * Converts a shift string to a Shift enum value. If the shift string is null,
     * it returns Shift.NINGUNO.
     * 
     * @param shift
     * @return
     */
    private static Shift toShift(String shift) {
        return shift == null ? Shift.NINGUNO : Shift.parse(shift);
    }

}
