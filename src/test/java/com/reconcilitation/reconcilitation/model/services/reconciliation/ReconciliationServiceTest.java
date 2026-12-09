package com.reconcilitation.reconcilitation.model.services.reconciliation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.reconcilitation.reconcilitation.model.RejectedRow;
import com.reconcilitation.reconcilitation.model.ScheduleReadResult;
import com.reconcilitation.reconcilitation.model.entities.BillingStatement;
import com.reconcilitation.reconcilitation.model.entities.ClaimedTurn;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.entities.ScheduledTurn;
import com.reconcilitation.reconcilitation.model.enums.Shift;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleExtraction;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleReader;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

/**
 * We test the ReconciliationService class in isolation,
 * mocking its dependencies (IScheduleReader and IScheduleExtraction) to focus
 * on the reconciliation logic. it will be easier to test the service without
 * worrying about the actual implementations of the reader and extractor.
 * ReconciliationServiceTest
 */
class ReconciliationServiceTest {

    // create mock instances of IScheduleReader and IScheduleExtraction
    private final IScheduleReader reader = mock(IScheduleReader.class);
    private final IScheduleExtraction extractor = mock(IScheduleExtraction.class);
    // provide mocks classes
    private final ReconciliationService service = new ReconciliationService(reader, extractor);

    /**
     * mock turn to create a ScheduledTurn object for testing purposes
     */
    private static ScheduledTurn turn(int month, int day) {
        return new ScheduledTurn(LocalDate.of(2026, month, day), Shift.DIA, "PEREZ ANA", 95000);
    }

    /**
     * mock statement to create a BillingStatement object
     * 
     * @param name the name of the nurse
     * @return a BillingStatement object
     */
    private static BillingStatement statement(String name) {
        return new BillingStatement(name, "2323232", "54543543",
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                List.of(new ClaimedTurn(LocalDate.of(2026, 10, 1), Shift.DIA)), 200000L);
    }

    /**
     * reconcile method simulates the reconciliation process by mocking the behavior
     * of the reader and extractor, and then calling the reconcile method of the
     * service.
     * 
     * @param statement
     * @return
     */
    private ReconciliationReport reconcile(BillingStatement statement) {
        when(reader.result(any())).thenReturn(new ScheduleReadResult(
                List.of(turn(10, 1), turn(10, 2), turn(11, 1)),
                List.of(new RejectedRow(5, "bad row"))));
        when(extractor.extractBillingStatement(anyList())).thenReturn(List.of(statement));
        return service.reconcile(new ByteArrayInputStream(new byte[0]), List.of());
    }

    /**
     * Test method that checks if the reconcile method correctly compares the
     * schedule with the billing statement and returns the expected
     * ReconciliationReport.
     */
    @Test
    void reconcileComparesScheduleWithStatement() {
        ReconciliationReport report = reconcile(statement("Ana Pérez"));

        assertEquals(List.of(new ReconciliationStatementRecord(
                "Ana Pérez", "2323232", "54543543", 2, 1, 200000, 190000, 10000)), report.records());
        assertEquals(1, report.rejectedRows().size());
    }

    /**
     * Test method that checks if the reconcile method correctly skips a billing statement
     */
    @Test
    void reconcileSkipsStatementWithoutMatchingNurse() {
        assertTrue(reconcile(statement("Luis Gomez")).records().isEmpty());
    }

    /**
     * Test method that checks if the matches method correctly identifies two names
     * as matching when they have at least two common words.
     */
    @Test
    void matchesNeedsTwoCommonWords() {
        assertTrue(service.matches("PEREZ ANA", "Ana Pérez"));
        assertFalse(service.matches("PEREZ ANA", "Ana Gomez"));
    }
}
