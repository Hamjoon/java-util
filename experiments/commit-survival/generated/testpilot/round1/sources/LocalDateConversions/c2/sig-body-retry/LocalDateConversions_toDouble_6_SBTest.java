package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.*;

public class LocalDateConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a LocalDate with a known epoch day value
        long epochDay = 1_234_567L;                     // days since 1970‑01‑01
        LocalDate date = LocalDate.ofEpochDay(epochDay);

        // Expected double value is the epoch day expressed as a double
        double expected = (double) epochDay;

        // Act: call the method under test (the Converter argument is not needed for LocalDate)
        double result = LocalDateConversions.toDouble(date, null);

        // Assert: the result matches the expected value
        assertEquals("Conversion of LocalDate to double failed", expected, result, 0.0);
    }
}
