package com.reconcilitation.reconcilitation.model;

import java.time.LocalDate;

import com.reconcilitation.reconcilitation.model.enums.Shift;

public record ClaimedTurn(LocalDate date, Shift shift, Long value) {
}
