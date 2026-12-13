package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class DoubleConversions_toLocalDate_6_STest {

    @Test
    public void testToLocalDate() {
        // Double representing the epoch day 0 should map to 1970‑01‑01
        Double epochZero = 0.0;
        LocalDate dateZero = DoubleConversions.toLocalDate(epochZero, null);
        assertEquals(LocalDate.ofEpochDay(0), dateZero);

        // Test a known date: 2021‑03‑15
        LocalDate expected = LocalDate.of(2021, 3, 15);
        Double epochDay = (double) expected.toEpochDay(); // exact integer value as double
        LocalDate actual = DoubleConversions.toLocalDate(epochDay, null);
        assertEquals(expected, actual);
    }
}
