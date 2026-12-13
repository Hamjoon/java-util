package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class InstantConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Create an Instant with both seconds and nanoseconds
        Instant instant = Instant.ofEpochSecond(1622548800L, 123_456_789L);
        // Expected double value: seconds + nanoseconds as fractional part
        double expected = 1622548800.123456789;
        // Call the method under test (converter is not needed for Instant handling)
        double actual = InstantConversions.toDouble(instant, null);
        // Verify the conversion is correct within a reasonable delta for double precision
        assertEquals(expected, actual, 1e-9);
    }
}
