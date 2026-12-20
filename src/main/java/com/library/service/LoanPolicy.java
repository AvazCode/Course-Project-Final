package com.library.service;

import java.math.BigDecimal;

/**
 * Library lending rules: loan duration, member limit and the fine for each overdue day.
 */
public final class LoanPolicy {

    public static final int DEFAULT_LOAN_PERIOD_DAYS = 14;
    public static final int DEFAULT_MAX_ACTIVE_LOANS = 5;
    public static final BigDecimal DEFAULT_FINE_PER_DAY = new BigDecimal("0.50");

    private final int loanPeriodDays;
    private final int maxActiveLoans;
    private final BigDecimal finePerDay;

    public LoanPolicy(int loanPeriodDays, int maxActiveLoans, BigDecimal finePerDay) {
        if (loanPeriodDays <= 0 || maxActiveLoans <= 0 || finePerDay == null || finePerDay.signum() < 0) {
            throw new IllegalArgumentException("Loan policy values must be positive");
        }
        this.loanPeriodDays = loanPeriodDays;
        this.maxActiveLoans = maxActiveLoans;
        this.finePerDay = finePerDay;
    }

    public static LoanPolicy defaultPolicy() {
        return new LoanPolicy(DEFAULT_LOAN_PERIOD_DAYS, DEFAULT_MAX_ACTIVE_LOANS, DEFAULT_FINE_PER_DAY);
    }

    public int getLoanPeriodDays() {
        return loanPeriodDays;
    }

    public int getMaxActiveLoans() {
        return maxActiveLoans;
    }

    public BigDecimal getFinePerDay() {
        return finePerDay;
    }
}
