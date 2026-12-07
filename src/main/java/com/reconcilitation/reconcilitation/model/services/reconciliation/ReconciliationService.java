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

/**
 * 
 * ReconciliationService is the implementation of IReconciliation contract to
 * handle the reconcilliation process.
 * !we use @Service decorator to put this class inside of IOC container.
 */
@Service
public class ReconciliationService implements IReconciliation {

    private final IScheduleReader reader;
    private final IScheduleExtraction extractor;

    /**
     * Constructor for ReconciliationService. Injects the required dependencies for
     * schedule reading and extraction.
     * 
     * @param reader    the IScheduleReader implementation for reading schedule CSV
     *                  data
     * @param extractor the IScheduleExtraction implementation for extracting
     *                  billing statements
     */
    public ReconciliationService(IScheduleReader reader, IScheduleExtraction extractor) {
        this.reader = reader;
        this.extractor = extractor;
    }

    @Override
    public ReconciliationReport reconcile(InputStream scheduleCsv, List<MultipartFile> statements) {
        ScheduleReadResult schedule = reader.result(scheduleCsv);
        List<BillingStatement> extractedStatements = extractor.extractBillingStatement(statements);

        return new ReconciliationReport(
                reconcileScheduleWithStatements(schedule, extractedStatements),
                schedule.rejectedRows());

    }

    /**
     * reconcileScheduleWithStatements method reconciles the schedule with the
     * billing statements.
     * It filters the shifts in the schedule based on the statement's nurse name and
     * date range, and creates a list of ReconciliationStatementRecord objects.
     * 
     * @param schedule   the ScheduleReadResult containing the schedule data
     * @param statements the list of BillingStatement objects to reconcile with the
     *                   schedule
     * @return a list of ReconciliationStatementRecord objects
     * @throws RuntimeException if an error occurs during the reconciliation process
     */
    private List<ReconciliationStatementRecord> reconcileScheduleWithStatements(ScheduleReadResult schedule,
            List<BillingStatement> statements) {

        try {

            List<ReconciliationStatementRecord> reconciliationStatements = new ArrayList<>();

            // ! Iterate through each billing statement and reconcile with the schedule
            statements.forEach(statement -> {

                // ! filter shifts by statement name match or contains schedule nurse name
                List<ScheduledTurn> filteredShiftsByName = schedule.turns().stream()
                        .filter(turn -> {
                            if (turn.date().isBefore(statement.periodStart())
                                    || turn.date().isAfter(statement.periodEnd())) {
                                return false;
                            }
                            return matches(turn.nurseName(), statement.nurseName());
                        })
                        .toList();

                // ! validate if the filtered shifts by name is not empty, then create a
                // ! ReconciliationStatementRecord
                if (!filteredShiftsByName.isEmpty()) {
                    reconciliationStatements.add(new ReconciliationStatementRecord(
                            statement.nurseName(),
                            statement.idNumber(),
                            statement.accountNumber(),
                            schedule.totalShiftsByName(filteredShiftsByName),
                            statement.totalClaimedShifts(),
                            statement.calculatedTotal(),
                            schedule.calculateTotalOfFilteredShifts(filteredShiftsByName),
                            statement.calculatedTotal()
                                    - schedule.calculateTotalOfFilteredShifts(filteredShiftsByName)));
                }

            });

            return reconciliationStatements;

        } catch (

        Exception e) {
            throw new RuntimeException("Error during reconciliation process " + e.getMessage());
        }
    }

    /**
     * matches method checks if the schedule name and statement name
     * have at least two common tokens (words) after normalizing and removing
     * accents.
     * 
     * @param scheduleName  the name from the schedule
     * @param statementName the name from the statement
     * @return true if the names match, otherwise false
     */
    public boolean matches(String scheduleName, String statementName) {
        Set<String> a = tokens(scheduleName);
        Set<String> b = tokens(statementName);
        Set<String> shorter = a.size() <= b.size() ? a : b; // find the shorter set of words
        Set<String> longer = a.size() <= b.size() ? b : a; // find the longer set of words
        // ! check if the shorter set has at least 2 words
        // ! and if all words in the shorter set are
        // ! contained in the bigger set
        return shorter.size() >= 2 && longer.containsAll(shorter);
    }

    /**
     * tokens method normalizes a name by removing accents, converting to uppercase,
     * and splitting it into a set of words to compare.
     * 
     * @param name the name to split into tokens
     * @return a set of normalized words from the name.
     */
    private Set<String> tokens(String name) {
        String clean = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "") // remove accents
                .toUpperCase(Locale.ROOT);
        return new HashSet<>(Arrays.asList(clean.trim().split("\\s+"))); // ! split by whitespace and return as a set
    }
}