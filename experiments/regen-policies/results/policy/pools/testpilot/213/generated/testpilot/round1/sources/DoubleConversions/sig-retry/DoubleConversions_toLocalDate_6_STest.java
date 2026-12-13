package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.*;

// The original test failed because DoubleConversions.toLocalDate expects a non‑null
// Converter instance.  Supplying a minimal stub that returns null for getOptions()
// satisfies the method contract for the purposes of this unit test.
public class DoubleConversions_toLocalDate_6_STest {

    // Minimal stub of the Converter class required by DoubleConversions.toLocalDate.
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        public Options getOptions() {
            // The conversion logic in DoubleConversions does not depend on any
            // specific options for the scenarios covered by this test, so returning
            // null is sufficient.
            return null;
        }
    };

    @Test
    public void testToLocalDate() {
        // Double representing the epoch day 0 should map to 1970‑01‑01
        Double epochZero = 0.0;
        LocalDate dateZero = DoubleConversions.toLocalDate(epochZero, STUB_CONVERTER);
        assertEquals(LocalDate.ofEpochDay(0), dateZero);

        // Test a known date: 2021‑03‑15
        LocalDate expected = LocalDate.of(2021, 3, 15);
        Double epochDay = (double) expected.toEpochDay(); // exact integer value as double
        LocalDate actual = DoubleConversions.toLocalDate(epochDay, STUB_CONVERTER);
        assertEquals(expected, actual);
    }
}
