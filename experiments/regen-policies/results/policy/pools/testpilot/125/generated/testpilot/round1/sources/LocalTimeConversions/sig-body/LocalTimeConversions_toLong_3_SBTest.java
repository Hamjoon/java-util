package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 */
public class LocalTimeConversions_toLong_3_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a LocalTime with a known nanosecond value.
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000); // 789 ms part
        // Expected milliseconds since start of day:
        // ((hours * 3600) + (minutes * 60) + seconds) * 1000 + millisFromNanos
        long expected = ((12L * 3600) + (34L * 60) + 56L) * 1000L + 789L;

        // The method does not use the Converter, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion.
        long actual = LocalTimeConversions.toLong(lt, mockConverter);

        // Assert: the returned value matches the expected milliseconds.
        assertEquals("Conversion of LocalTime to milliseconds is incorrect", expected, actual);
    }
}
