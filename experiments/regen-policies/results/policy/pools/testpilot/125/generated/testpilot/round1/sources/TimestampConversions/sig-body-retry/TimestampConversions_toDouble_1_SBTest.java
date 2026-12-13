package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Duration;
import java.time.Instant;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 *
 * The {@code TimestampConversions.toDouble(Object, Converter)} implementation only
 * understands {@link java.sql.Timestamp} (and a few other legacy types).  Passing a
 * {@link java.time.Duration} or {@link java.time.Instant} directly therefore results
 * in a {@code ClassCastException}.  To test the conversion logic we first convert the
 * {@code Duration} and {@code Instant} to a {@code java.sql.Timestamp} and then verify
 * that the resulting {@code double} value matches the expected number of seconds.
 */
public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – it is not used for the types we test,
        // but the method signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣  Test conversion from a java.time.Duration (converted to Timestamp first).
        Duration duration = Duration.ofSeconds(2, 250_000_000); // 2.25 seconds
        Instant instantFromDuration = Instant.ofEpochSecond(duration.getSeconds(), duration.getNano());
        Timestamp timestampFromDuration = Timestamp.from(instantFromDuration);
        double fromDuration = TimestampConversions.toDouble(timestampFromDuration, mockConverter);
        assertEquals("Duration (as Timestamp) should be converted to its exact double representation",
                2.25, fromDuration, 1e-12);

        // 2️⃣  Test conversion from a java.time.Instant (converted to Timestamp first).
        // Instant of 10 seconds and 500,000,000 nanoseconds = 10.5 seconds since epoch.
        Instant instant = Instant.ofEpochSecond(10, 500_000_000);
        Timestamp timestampFromInstant = Timestamp.from(instant);
        double fromInstant = TimestampConversions.toDouble(timestampFromInstant, mockConverter);
        assertEquals("Instant (as Timestamp) should be converted to its exact double representation",
                10.5, fromInstant, 1e-12);
    }
}
