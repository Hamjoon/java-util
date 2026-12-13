package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class DoubleConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Whole‑second double
        Double whole = 1622548800.0;
        Instant expectedWhole = Instant.ofEpochSecond(1622548800L, 0L);
        assertEquals("Whole seconds conversion failed", expectedWhole,
                DoubleConversions.toInstant(whole, null));

        // Positive double with fractional nanoseconds
        Double fraction = 1622548800.123456789;
        long secondsFrac = (long) fraction.doubleValue(); // 1622548800
        long nanosFrac = Math.round((fraction - secondsFrac) * 1_000_000_000);
        Instant expectedFraction = Instant.ofEpochSecond(secondsFrac, nanosFrac);
        assertEquals("Fractional seconds conversion failed", expectedFraction,
                DoubleConversions.toInstant(fraction, null));

        // Negative double with fractional part (tests normalization of negative nanos)
        Double negative = -1.5;
        long secondsNeg = (long) negative.doubleValue(); // -1
        long nanosNeg = Math.round((negative - secondsNeg) * 1_000_000_000); // -500_000_000
        Instant expectedNegative = Instant.ofEpochSecond(secondsNeg, nanosNeg);
        assertEquals("Negative fractional conversion failed", expectedNegative,
                DoubleConversions.toInstant(negative, null));

        // Non‑Double input should throw ClassCastException
        try {
            DoubleConversions.toInstant("not a double", null);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
