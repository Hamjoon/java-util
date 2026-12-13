package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;

public class LocalDateTimeConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a known Instant instance
        Instant instant = Instant.now();

        // Act: compute the double value via the method under test
        double actual = LocalDateTimeConversions.toDouble(instant, null);

        // Assert: the result must be identical to the value produced by InstantConversions.toDouble
        double expected = InstantConversions.toDouble(instant, null);
        assertEquals("LocalDateTimeConversions.toDouble should delegate to InstantConversions.toDouble",
                     expected, actual, 0.0);
    }
}
