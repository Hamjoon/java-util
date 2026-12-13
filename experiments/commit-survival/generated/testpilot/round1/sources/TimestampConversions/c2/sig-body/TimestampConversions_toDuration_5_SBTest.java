package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.time.Duration;

/**
 * Tests for {@link TimestampConversions#toDuration(Object, Converter)}.
 */
public class TimestampConversions_toDuration_5_SBTest {

    @Test
    public void testToDuration() {
        // Arrange: a known timestamp (including milliseconds and nanoseconds)
        long epochMillis = 1_234_567_890_123L; // 2009-02-13T23:31:30.123Z
        Timestamp timestamp = new Timestamp(epochMillis);
        // java.sql.Timestamp stores nanoseconds separately; set a non‑zero nanos part to verify full precision
        timestamp.setNanos(123_456_789); // adds 0.123456789 seconds

        // Expected Duration is the exact amount of time since the epoch represented by the Timestamp
        Duration expected = Duration.ofMillis(epochMillis).plusNanos(123_456_789 - (epochMillis % 1000) * 1_000_000L);

        // Act: invoke the method under test
        Duration actual = TimestampConversions.toDuration(timestamp, null);

        // Assert: the returned Duration matches the expected value
        assertEquals("Duration seconds should match", expected.getSeconds(), actual.getSeconds());
        assertEquals("Duration nanos should match", expected.getNano(), actual.getNano());
        assertEquals("Full Duration objects should be equal", expected, actual);
    }
}
