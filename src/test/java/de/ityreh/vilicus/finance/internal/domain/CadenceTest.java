package de.ityreh.vilicus.finance.internal.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CadenceTest {

    @Test
    void mapsMedianIntervals() {
        assertEquals(Cadence.WEEKLY, Cadence.fromMedianInterval(7));
        assertEquals(Cadence.MONTHLY, Cadence.fromMedianInterval(30));
        assertEquals(Cadence.QUARTERLY, Cadence.fromMedianInterval(91));
        assertEquals(Cadence.YEARLY, Cadence.fromMedianInterval(365));
        assertNull(Cadence.fromMedianInterval(45));
    }

    @Test
    void advancesOnePeriod() {
        LocalDate date = LocalDate.of(2026, 1, 31);
        assertEquals(LocalDate.of(2026, 2, 7), Cadence.WEEKLY.advance(date));
        assertEquals(LocalDate.of(2026, 2, 28), Cadence.MONTHLY.advance(date));
        assertEquals(LocalDate.of(2026, 4, 30), Cadence.QUARTERLY.advance(date));
        assertEquals(LocalDate.of(2027, 1, 31), Cadence.YEARLY.advance(date));
    }
}
