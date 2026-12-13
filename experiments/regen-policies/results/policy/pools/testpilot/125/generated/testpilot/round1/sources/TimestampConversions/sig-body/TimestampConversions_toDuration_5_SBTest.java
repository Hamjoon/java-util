package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;

/**
 * Tests for {@link TimestampConversions#toDuration(Object, Converter)}.
 */
public class TimestampConversions_toDuration_5_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – a known timestamp (epoch millis) and a dummy converter
        long epochMillis = 123_456_789L;
        Timestamp ts = new Timestamp(epochMillis);
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act – convert the timestamp to a Duration
        Duration result = TimestampConversions.toDuration(ts, dummyConverter);

        // Assert – the Duration should represent the same number of milliseconds since the epoch
        assertEquals("Duration should equal the timestamp's epoch milliseconds",
                Duration.ofMillis(epochMillis), result);

        // -----------------------------------------------------------------
        // Additional check: passing a non‑Timestamp should result in a
        // ClassCastException because the implementation casts directly.
        // -----------------------------------------------------------------
        Object notATimestamp = new Object();
        try {
            TimestampConversions.toDuration(notATimestamp, dummyConverter);
            fail("Expected ClassCastException when converting a non‑Timestamp object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
