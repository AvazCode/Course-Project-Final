package com.library.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Clock whose current date can be moved forward in tests.
 */
public class MutableClock extends Clock {

    private LocalDate today;

    public MutableClock(LocalDate today) {
        this.today = today;
    }

    public void plusDays(long days) {
        today = today.plusDays(days);
    }

    public LocalDate today() {
        return today;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return today.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
