package de.ityreh.vilicus.finance.internal.domain;

import java.time.LocalDate;

/** Repetition of a bill. */
public enum Cadence {
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY;

    public LocalDate advance(LocalDate date) {
        return switch (this) {
            case WEEKLY -> date.plusWeeks(1);
            case MONTHLY -> date.plusMonths(1);
            case QUARTERLY -> date.plusMonths(3);
            case YEARLY -> date.plusYears(1);
        };
    }

    /** Maps a median day interval to a cadence, or null if it fits none. */
    public static Cadence fromMedianInterval(long days) {
        if (days >= 6 && days <= 8) {
            return WEEKLY;
        }
        if (days >= 27 && days <= 32) {
            return MONTHLY;
        }
        if (days >= 85 && days <= 95) {
            return QUARTERLY;
        }
        if (days >= 350 && days <= 380) {
            return YEARLY;
        }
        return null;
    }
}
