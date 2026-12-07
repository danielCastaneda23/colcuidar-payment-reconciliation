package com.reconcilitation.reconcilitation.controllers.mappers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.reconcilitation.reconcilitation.controllers.dto.ReconciliationResponse;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

/**
 * 
 * ScheduleMapper handles to transfer information between components with loose
 * coupling.
 * ! it use @Component decorator, it means we are adding a new component to our
 * ! IOC set for dependency injection on other components (Spring Boot tool)
 */
@Component
public class ScheduleMapper {

    /**
     * uploadResponse handles model result and turn it into a data transfer object
     * (DTO) to transfer back to client
     *
     * @param result model entity result from service's response
     * @return DTO to transfer back to client
     */
    public ReconciliationResponse uploadResponse(ReconciliationReport result) {
        List<ReconciliationResponse.ReconciliationStatementResponse> records = new ArrayList<>();
        // ! we are using a for loop to iterate over the model's result and create a new
        // ! DTO for each record
        for (ReconciliationStatementRecord record : result.records()) {
            records.add(new ReconciliationResponse.ReconciliationStatementResponse(
                    record.nurseName(),
                    record.id(),
                    record.accountNumber(),
                    record.totalScheduledShifts(),
                    record.totalClaimedShifts(),
                    record.totalClaimedValue(),
                    record.totalScheduledValue(),
                    record.totalDifferenceValue()));
        }
        List<ReconciliationResponse.RejectedRowResponse> rejected = result.rejectedRows().stream()
                .map(row -> new ReconciliationResponse.RejectedRowResponse(row.rowNumber(), row.reason()))
                .toList();
        return new ReconciliationResponse(records, rejected);
    }
}
