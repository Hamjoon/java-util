package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class LocalDateTimeConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789);
        // Convert to Instant using UTC – this matches the conversion strategy used inside
        // LocalDateTimeConversions.toDouble (it first turns the LocalDateTime into an Instant).
        Instant instant = ldt.toInstant(ZoneOffset.UTC);

        // Act: compute the double value via the method under test
        double actual = LocalDateTimeConversions.toDouble(ldt, null);

        // Assert: the result must be identical to the value produced by InstantConversions.toDouble
        double expected = InstantConversions.toDouble(instant, null);
        assertEquals(
                "LocalDateTimeConversions.toDouble should delegate to InstantConversions.toDouble",
                expected,
                actual,
                0.0
        );
    }
}
