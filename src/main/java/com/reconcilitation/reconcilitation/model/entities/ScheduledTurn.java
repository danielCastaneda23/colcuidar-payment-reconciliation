package com.reconcilitation.reconcilitation.model.entities;

import java.time.LocalDate;

import com.reconcilitation.reconcilitation.model.enums.Shift;

/**
 * 
 * ScheduledTurn represents a scheduled turn for a nurse on the operation's team spreadsheets
 * @param date save date of turn
 * @param shift kind of shift
 * @param nurseName name of nurse assistant
 * @param value value of shift
 */
public record ScheduledTurn(LocalDate date, Shift shift, String nurseName, long value) {

}
