package com.reconcilitation.reconcilitation.model.services.extraction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.reconcilitation.reconcilitation.model.entities.BillingStatement;
import com.reconcilitation.reconcilitation.model.entities.ClaimedTurn;
import com.reconcilitation.reconcilitation.model.enums.Shift;

/**
 * Test class for the StatementParser.
 * StatementParserTest
 */
class StatementParserTest {

    /**
     * Parse a JSON string representing a billing statement and assert that the resulting BillingStatement object has the expected values.
     */
    @Test
    void parsesStatement() {
        String json = """
                {"nurseName":"Ana Perez","idNumber":"232321","accountNumber":"34133","periodStart":"2026-10-01",
                "periodEnd":"2026-10-31","claimedTotal":190000,"turns":[{"date":"2026-10-01","shift":"DIA"},{"date":"2026-10-02","shift":"noche"}]}""";

        assertEquals(new BillingStatement("Ana Perez", "232321", "34133",
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                List.of(new ClaimedTurn(LocalDate.of(2026, 10, 1), Shift.DIA),
                        new ClaimedTurn(LocalDate.of(2026, 10, 2), Shift.NOCHE)),
                190000L), StatementParser.parse(json));
    }

    /**
     * Test when the JSON string has missing values for date and shift, the resulting BillingStatement object should have null values for those fields.
     */
    @Test
    void testParseError() {
        BillingStatement statement = StatementParser.parse("""
                {"nurseName":"Ana Perez","turns":[{"date":null,"shift":null}]}
                """);

        assertNull(statement.periodStart());
        assertEquals(0, statement.calculatedTotal());
        assertEquals(new ClaimedTurn(null, Shift.NINGUNO), statement.turns().get(0));
    }

    /**
     * Test when the JSON string is invalid, the parse method should throw an IllegalStateException.
     */
    @Test
    void testInvalidJson() {
        assertThrows(IllegalStateException.class, () -> StatementParser.parse("not json"));
    }

    /**
     * Test when the JSON string has an unknown shift value
     */
    @Test
    void testUnknownShift() {
        assertThrows(IllegalArgumentException.class, () -> StatementParser.parse("""
                {"turns":[{"date":"2026-10-01","shift":"X"}]}
                """));
    }
}
