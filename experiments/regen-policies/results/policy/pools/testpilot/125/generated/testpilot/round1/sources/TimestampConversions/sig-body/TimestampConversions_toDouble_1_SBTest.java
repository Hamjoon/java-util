package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Duration;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 */
public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – it is not used for the types we test,
        // but the method signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣  Test conversion from a java.time.Duration.
        Duration duration = Duration.ofSeconds(2, 250_000_000); // 2.25 seconds
        double fromDuration = TimestampConversions.toDouble(duration, mockConverter);
        assertEquals("Duration should be converted to its exact double representation",
                2.25, fromDuration, 1e-12);

        // 2️⃣  Test conversion from a java.time.Instant.
        // Instant of 10 seconds and 500,000,000 nanoseconds = 10.5 seconds since epoch.
        Instant instant = Instant.ofEpochSecond(10, 500_000_000);
        double fromInstant = TimestampConversions.toDouble(instant, mockConverter);
        assertEquals("Instant should be converted to its exact double representation",
                10.5, fromInstant, 1e-12);
    }
}
