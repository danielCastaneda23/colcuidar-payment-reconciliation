package com.reconcilitation.reconcilitation.model;

import java.util.List;

import com.reconcilitation.reconcilitation.model.entities.ScheduledTurn;

/**
 * 
 * ScheduleReadResult entitie is in charge of having succesful and rejected
 * uploaded turns
 * 
 * @param turns        saved
 * @param rejectedRows rejected rows
 */
public record ScheduleReadResult(List<ScheduledTurn> turns, List<RejectedRow> rejectedRows) {

    /**
     * Consctructor create a new List of turns to avoid mutable object on the future
     * 
     * @param turns
     * @param rejectedRows
     */
    public ScheduleReadResult {
        turns = List.copyOf(turns);
        rejectedRows = List.copyOf(rejectedRows);
    }

    /**
     * Calculate total to be paid of filtered shifts
     * @param filteredShifts
     * @return
     */
    public int totalShiftsByName(List<ScheduledTurn> filteredShifts) {
        return filteredShifts.stream().mapToInt(turn -> 1).sum();
    }
    /**
     * Calculate total of filtered shifts
     * @param filteredShifts
     * @return
     */
    public long calculateTotalOfFilteredShifts(List<ScheduledTurn> filteredShifts) {
        return filteredShifts.stream().mapToLong(ScheduledTurn::value).sum();
    }
}
