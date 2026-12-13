package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class InstantConversions_toDouble_5_SBDTest {

    @Test
    public void testToDouble() {
        // Prepare a set of test instants and their expected double values (seconds with fractional part)
        Object[][] data = new Object[][]{
                {Instant.ofEpochSecond(0L, 0), 0.0},
                {Instant.ofEpochSecond(1L, 0), 1.0},
                {Instant.ofEpochSecond(1L, 500_000_000), 1.5},
                {Instant.ofEpochSecond(-1L, 250_000_000), -0.75},
                {Instant.ofEpochSecond(123456789L, 123_456_789), 123456789.12345679},
                {Instant.ofEpochSecond(-123456789L, 876_543_210), -123456788.12345679}
        };

        // The Converter argument is not used by the implementation, so we can safely pass null.
        Converter dummyConverter = null;

        for (Object[] entry : data) {
            Instant instant = (Instant) entry[0];
            double expected = (double) entry[1];
            double actual = InstantConversions.toDouble(instant, dummyConverter);
            // Use a small delta because double arithmetic may introduce rounding errors.
            assertEquals("Incorrect conversion for instant: " + instant, expected, actual, 1e-12);
        }
    }
}
