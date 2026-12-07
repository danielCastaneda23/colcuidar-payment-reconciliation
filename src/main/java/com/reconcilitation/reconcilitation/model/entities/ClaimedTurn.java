package com.reconcilitation.reconcilitation.model.entities;

import java.time.LocalDate;

import com.reconcilitation.reconcilitation.model.enums.Shift;

/**
 * 
 * ClaimedTurn represents a claimed turn for a nurse, including the date and shift type.
 * @param date
 * @param shift
 */
public record ClaimedTurn(LocalDate date, Shift shift) {
}
