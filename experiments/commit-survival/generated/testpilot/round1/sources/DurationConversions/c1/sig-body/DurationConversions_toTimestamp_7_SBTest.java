package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.time.Instant;
import java.sql.Timestamp;
import org.mockito.Mockito;

public class DurationConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known duration and a mock Converter (not used by the method)
        Duration duration = Duration.ofSeconds(12345).plusNanos(678_000_000); // 12345.678 seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected Timestamp: epoch + duration
        Instant expectedInstant = Instant.EPOCH.plus(duration);
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);

        // Act: invoke the method under test
        Timestamp actualTimestamp = DurationConversions.toTimestamp(duration, mockConverter);

        // Assert: the returned Timestamp matches the expected value
        assertEquals("Timestamp should represent epoch plus the given duration", expectedTimestamp, actualTimestamp);

        // Additional check: passing a non‑Duration object should result in a ClassCastException
        Object notADuration = "not a duration";
        try {
            DurationConversions.toTimestamp(notADuration, mockConverter);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
