package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

/**
 * Tests for {@link LocalDateTimeConversions#toLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a known Instant and a mock Converter that should never be used.
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        long expected = instant.toEpochMilli();

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        long actual = LocalDateTimeConversions.toLong(instant, mockConverter);

        // Assert: the returned value matches the epoch‑millis of the Instant.
        assertEquals("The conversion to long should equal the Instant's epoch milli value.", expected, actual);

        // Verify that the mock Converter was never interacted with (the method should handle Instant directly).
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
