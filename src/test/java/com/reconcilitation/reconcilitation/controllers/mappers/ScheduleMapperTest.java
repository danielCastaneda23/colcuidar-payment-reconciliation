package com.reconcilitation.reconcilitation.controllers.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.reconcilitation.reconcilitation.controllers.dto.ReconciliationResponse;
import com.reconcilitation.reconcilitation.model.RejectedRow;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

class ScheduleMapperTest {

    private final ScheduleMapper mapper = new ScheduleMapper();

    @Test
    void mapsRecordsAndRejectedRows() {
        ReconciliationReport report = new ReconciliationReport(
                List.of(new ReconciliationStatementRecord("PEREZ ANA", "123", "456", 2, 1, 200000, 190000, 10000)),
                List.of(new RejectedRow(5, "no shift")));

        assertEquals(new ReconciliationResponse(
                List.of(new ReconciliationResponse.ReconciliationStatementResponse(
                        "PEREZ ANA", "123", "456", 2, 1, 200000, 190000, 10000)),
                List.of(new ReconciliationResponse.RejectedRowResponse(5, "no shift"))),
                mapper.uploadResponse(report));
    }

    @Test
    void mapsEmptyReport() {
        assertEquals(new ReconciliationResponse(List.of(), List.of()),
                mapper.uploadResponse(new ReconciliationReport(List.of(), List.of())));
    }
}
