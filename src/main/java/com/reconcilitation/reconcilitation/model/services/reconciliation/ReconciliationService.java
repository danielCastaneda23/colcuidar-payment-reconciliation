package com.reconcilitation.reconcilitation.model.services.reconciliation;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.ScheduleReadResult;
import com.reconcilitation.reconcilitation.model.entities.BillingStatement;
import com.reconcilitation.reconcilitation.model.entities.ReconciliationStatementRecord;
import com.reconcilitation.reconcilitation.model.entities.ScheduledTurn;
import com.reconcilitation.reconcilitation.model.interfaces.IReconciliation;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleExtraction;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleReader;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;

@Service
public class ReconciliationService implements IReconciliation {

    private final IScheduleReader reader;
    private final IScheduleExtraction extractor;

    public ReconciliationService(IScheduleReader reader, IScheduleExtraction extractor) {
        this.reader = reader;
        this.extractor = extractor;
    }

    @Override
    public ReconciliationReport reconcile(InputStream scheduleCsv, List<MultipartFile> statements) {
        ScheduleReadResult schedule = reader.result(scheduleCsv);
        List<BillingStatement> extractedStatements = extractor.extractBillingStatement(statements);

        // System.out.println("Extracted Statements: " + extractedStatements);

        return new ReconciliationReport(
                reconcileScheduleWithStatements(schedule, extractedStatements),
                schedule.rejectedRows());

    }

    private List<ReconciliationStatementRecord> reconcileScheduleWithStatements(ScheduleReadResult schedule,
            List<BillingStatement> statements) {

        try {

            List<ReconciliationStatementRecord> reconciliationStatements = new ArrayList<>();

            // filter shifts by statement name match or contains schedule nurse name
            statements.forEach(statement -> {

                List<ScheduledTurn> filteredShiftsByName = schedule.turns().stream()
                        .filter(turn -> {
                            if (turn.date().isBefore(statement.periodStart())
                                    || turn.date().isAfter(statement.periodEnd())) {
                                return false;
                            }
                            return matches(turn.nurseName(), statement.nurseName());
                        })
                        .toList();

                if (!filteredShiftsByName.isEmpty()) {
                    reconciliationStatements.add(new ReconciliationStatementRecord(
                            statement.nurseName(),
                            statement.idNumber(),
                            statement.accountNumber(),
                            schedule.totalShiftsByName(filteredShiftsByName),
                            statement.totalClaimedShifts(),
                            statement.calculatedTotal(),
                            schedule.calculateTotalOfFilteredShifts(filteredShiftsByName),
                            statement.calculatedTotal() - schedule.calculateTotalOfFilteredShifts(filteredShiftsByName),
                            statement.notes()));
                }

            });

            // System.out.println("Reconciliation Statements: " + reconciliationStatements);

            return reconciliationStatements;

        } catch (

        Exception e) {
            throw new RuntimeException("Error during reconciliation process " + e.getMessage());
        }
    }

    public boolean matches(String scheduleName, String statementName) {
        Set<String> a = tokens(scheduleName);
        Set<String> b = tokens(statementName);
        Set<String> shorter = a.size() <= b.size() ? a : b;
        Set<String> longer = a.size() <= b.size() ? b : a;
        return shorter.size() >= 2 && longer.containsAll(shorter);
    }

    private Set<String> tokens(String name) {
        String clean = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "") // remove accents
                .toUpperCase(Locale.ROOT);
        return new HashSet<>(Arrays.asList(clean.trim().split("\\s+")));
    }
}