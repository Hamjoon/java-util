package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;

/**
 * Tests for {@link DoubleConversions#toDuration(Object, Converter)}.
 */
public class DoubleConversions_toDuration_12_SBTest {

    @Test
    public void testToDuration() {
        // A set of representative double values, including positive, negative and fractional parts.
        Object[] inputs = {
                0.0,
                1.5,
                -2.75,
                123456789.987654321,
                -0.000000001,   // very small negative fraction
                9.999999999      // just under 10 seconds
        };

        for (Object input : inputs) {
            // Call the method under test.
            Duration actual = DoubleConversions.toDuration(input, null);

            // Compute the expected Duration using the same algorithm as the implementation.
            double d = (Double) input;
            long seconds = (long) d;
            long nanoAdjustment = (long) ((d - seconds) * 1_000_000_000L);
            Duration expected = Duration.ofSeconds(seconds, nanoAdjustment);

            // Verify that the actual result matches the expected one.
            assertEquals("Failed for input: " + d, expected, actual);
        }

        // Verify that a non‑Double argument results in a ClassCastException.
        try {
            DoubleConversions.toDuration("not a double", null);
            fail("Expected ClassCastException when passing a non‑Double argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
