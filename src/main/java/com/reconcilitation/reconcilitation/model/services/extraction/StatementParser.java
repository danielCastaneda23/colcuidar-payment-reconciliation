package com.reconcilitation.reconcilitation.model.services.extraction;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reconcilitation.reconcilitation.model.entities.BillingStatement;
import com.reconcilitation.reconcilitation.model.entities.ClaimedTurn;
import com.reconcilitation.reconcilitation.model.enums.Shift;

public class StatementParser {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private record ExtractedTurn(String date, String shift) {
    }

    private record ExtractedStatement(String nurseName, String idNumber, String accountNumber, String periodStart,
            String periodEnd, Long claimedTotal, String notes, List<ExtractedTurn> turns) {
    }

    private static ClaimedTurn toTurn(ExtractedTurn t) {
        return new ClaimedTurn(toDate(t.date()), toShift(t.shift()));
    }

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
                    e.claimedTotal(),
                    e.notes());

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("The model returned invalid JSON", ex);
        }
    }

    private static LocalDate toDate(String date) {
        return date == null ? null : LocalDate.parse(date);
    }
    private static Shift toShift(String shift) {
        return shift == null ? Shift.NINGUNO : Shift.parse(shift);
    }

}
