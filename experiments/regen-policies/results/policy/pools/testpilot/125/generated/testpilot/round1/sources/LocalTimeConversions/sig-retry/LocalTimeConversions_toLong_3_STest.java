package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 */
public class LocalTimeConversions_toLong_3_STest {

    @Test
    public void testToLong() {
        // Arrange – a LocalTime instance and the expected nanoseconds‑of‑day value.
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        long expectedNanos = 45_296_789_123_456L; // ((12*3600)+(34*60)+56)*1_000_000_000 + 789_123_456

        // Act – direct conversion from a LocalTime object (converter not required).
        long resultFromLocalTime = LocalTimeConversions.toLong(time, null);

        // Assert – the conversion yields the correct nanoseconds value.
        assertEquals("Conversion from LocalTime should produce correct nanoseconds",
                     expectedNanos, resultFromLocalTime);

        // -----------------------------------------------------------------
        // Now test conversion when the source is a String and a Converter is supplied.
        // The Converter is mocked to return the same LocalTime instance for the given string.
        Converter mockConverter = Mockito.mock(Converter.class);
        String timeString = "12:34:56.789123456";

        // The actual Cedar Converter API uses `convert` (not `convertIfNecessary`).
        Mockito.when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(time);

        // Act – conversion from a String using the mocked Converter.
        long resultFromString = LocalTimeConversions.toLong(timeString, mockConverter);

        // Assert – the result must match the same nanoseconds value.
        assertEquals("Conversion from String via Converter should produce correct nanoseconds",
                     expectedNanos, resultFromString);

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(timeString, LocalTime.class);
    }
}
