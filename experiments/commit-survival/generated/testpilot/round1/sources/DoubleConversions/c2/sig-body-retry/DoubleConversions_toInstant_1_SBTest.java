package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

/**
 * Tests for {@link DoubleConversions#toInstant(Object, Converter)}.
 */
public class DoubleConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // The method does not use the Converter, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Simple positive double with fractional part
        // --------------------------------------------------------------------
        Double d1 = 12345.6789;
        long seconds1 = (long) Math.floor(d1); // 12345
        long nanos1 = Math.round((d1 - seconds1) * 1_000_000_000L); // expected nanoseconds
        Instant expected1 = Instant.ofEpochSecond(seconds1, nanos1);
        Instant actual1 = DoubleConversions.toInstant(d1, mockConverter);
        assertEquals("Positive double conversion failed", expected1, actual1);

        // --------------------------------------------------------------------
        // 2. Negative double (uses floor to handle the fractional part correctly)
        // --------------------------------------------------------------------
        Double d2 = -10.5;
        long seconds2 = (long) Math.floor(d2); // -11
        long nanos2 = Math.round((d2 - seconds2) * 1_000_000_000L); // 500_000_000
        Instant expected2 = Instant.ofEpochSecond(seconds2, nanos2);
        Instant actual2 = DoubleConversions.toInstant(d2, mockConverter);
        assertEquals("Negative double conversion failed", expected2, actual2);

        // --------------------------------------------------------------------
        // 3. Rounding edge case where nanoseconds round up to 1_000_000_000
        //    (Instant should normalise to the next second with zero nanos)
        // --------------------------------------------------------------------
        Double d3 = 1.9999999995; // seconds = 1, fraction ≈ 0.9999999995
        long seconds3 = (long) Math.floor(d3); // 1
        long nanos3 = Math.round((d3 - seconds3) * 1_000_000_000L); // 1_000_000_000
        // Normalise manually: if nanos == 1_000_000_000, increment seconds and set nanos to 0
        Instant expected3 = (nanos3 == 1_000_000_000L)
                ? Instant.ofEpochSecond(seconds3 + 1, 0)
                : Instant.ofEpochSecond(seconds3, nanos3);
        Instant actual3 = DoubleConversions.toInstant(d3, mockConverter);
        assertEquals("Rounding edge case conversion failed", expected3, actual3);
    }
}
