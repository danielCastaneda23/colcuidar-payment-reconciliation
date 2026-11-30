package com.reconcilitation.reconcilitation.model.services.reconciliation;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.ScheduleReadResult;
import com.reconcilitation.reconcilitation.model.entities.BillingStatement;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.entities.ScheduledTurn;
import com.reconcilitation.reconcilitation.model.interfaces.IReconciliation;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleExtraction;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleReader;

@Service
public class ReconciliationService implements IReconciliation {

    private final IScheduleReader reader;
    private final IScheduleExtraction extractor;

    public ReconciliationService(IScheduleReader reader, IScheduleExtraction extractor) {
        this.reader = reader;
        this.extractor = extractor;
    }

    @Override
    public List<ReconciliationStatementRecord> reconcile(InputStream scheduleCsv, List<MultipartFile> statements) {
        ScheduleReadResult schedule = reader.result(scheduleCsv);
        BillingStatement extractedStatements = extractor.extractBillingStatement(statements);

        System.out.println("Extracted Statements: " + extractedStatements);

        return reconcileScheduleWithStatements(schedule, extractedStatements);

    }

    private List<ReconciliationStatementRecord> reconcileScheduleWithStatements(ScheduleReadResult schedule,
            BillingStatement statements) {

        try {

            List<ReconciliationStatementRecord> reconciliationStatements = new ArrayList<>();

            // filter shifts by statement name match or contains schedule nurse name
            List<ScheduledTurn> filteredShiftsByName = schedule.turns().stream()
                    .filter(turn -> {
                        System.out.println("Checking turn: " + turn.nurseName() + " against statement: " + statements.nurseName());

                        return statements.nurseName() != null && turn.nurseName() != null
                                && (turn.nurseName().equalsIgnoreCase(statements.nurseName())
                                        || turn.nurseName().toLowerCase()
                                                .contains(statements.nurseName().toLowerCase()));
                    })
                    .toList();

            if (filteredShiftsByName.isEmpty()) {
                return reconciliationStatements; // Return empty list if no matching shifts found
            }

            reconciliationStatements.add(new ReconciliationStatementRecord(
                    statements.nurseName(),
                    statements.accountNumber(),
                    statements.idNumber(),
                    schedule.totalShiftsByName(filteredShiftsByName),
                    statements.totalClaimedShifts(),
                    statements.calculatedTotal(),
                    schedule.calculateTotalOfFilteredShifts(filteredShiftsByName),
                    statements.calculatedTotal() - schedule.calculateTotalOfFilteredShifts(filteredShiftsByName),
                    statements.notes()));

            return reconciliationStatements;

        } catch (

        Exception e) {
            throw new RuntimeException("Error during reconciliation process " + e.getMessage());
        }
    }
}