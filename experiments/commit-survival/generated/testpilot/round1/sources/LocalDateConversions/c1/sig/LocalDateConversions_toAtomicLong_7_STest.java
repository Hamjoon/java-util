package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

public class LocalDateConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Test conversion of a known LocalDate (epoch day 0)
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        AtomicLong resultEpoch = LocalDateConversions.toAtomicLong(epoch, null);
        assertNotNull("Result should not be null for epoch date", resultEpoch);
        assertEquals("AtomicLong value should be 0 for epoch date", 0L, resultEpoch.get());

        // Test conversion of another date
        LocalDate date = LocalDate.of(2000, 1, 1);
        long expected = date.toEpochDay(); // number of days since 1970‑01‑01
        AtomicLong result = LocalDateConversions.toAtomicLong(date, null);
        assertNotNull("Result should not be null for a valid LocalDate", result);
        assertEquals("AtomicLong value should match the epoch day of the date", expected, result.get());

        // Test that passing a non‑LocalDate returns null (expected behavior for unsupported types)
        String notADate = "2023-01-01";
        AtomicLong resultInvalid = LocalDateConversions.toAtomicLong(notADate, null);
        assertNull("Result should be null when the source object is not a LocalDate", resultInvalid);
    }
}
