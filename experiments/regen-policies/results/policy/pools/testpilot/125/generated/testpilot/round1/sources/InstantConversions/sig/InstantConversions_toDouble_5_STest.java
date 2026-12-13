package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toDouble(Object, Converter)}.
 */
public class InstantConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // An instant representing 2021‑01‑01T00:00:00.500Z
        Instant instant = Instant.ofEpochSecond(1609459200L, 500_000_000L);
        // Expected double value: seconds since the epoch with fractional part for nanos
        double expected = 1609459200.5;

        double actual = InstantConversions.toDouble(instant, null);

        // Verify that the conversion yields the expected double value (allowing a tiny rounding error)
        assertEquals("Instant should be converted to its epoch‑second representation as a double",
                     expected, actual, 1e-9);
    }
}
