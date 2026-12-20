package com.library.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanTest {

    private static final LocalDate ISSUED = LocalDate.of(2026, 1, 1);
    private static final LocalDate DUE = LocalDate.of(2026, 1, 15);

    @Test
    void statusIsActiveUntilDueDateInclusive() {
        Loan loan = new Loan(1, 1, 1, ISSUED, DUE, null);
        assertEquals(LoanStatus.ACTIVE, loan.getStatus(DUE));
        assertFalse(loan.isReturned());
    }

    @Test
    void statusIsOverdueAfterDueDate() {
        Loan loan = new Loan(1, 1, 1, ISSUED, DUE, null);
        assertEquals(LoanStatus.OVERDUE, loan.getStatus(DUE.plusDays(1)));
    }

    @Test
    void statusIsReturnedWhenReturnDateIsSet() {
        Loan loan = new Loan(1, 1, 1, ISSUED, DUE, DUE.plusDays(10));
        assertTrue(loan.isReturned());
        assertEquals(LoanStatus.RETURNED, loan.getStatus(DUE.plusDays(30)));
    }
}
