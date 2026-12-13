package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the method under test should not need it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert from a well‑formed ISO‑8601 time string (with fractional seconds)
        Object fromString = "12:34:56.789";
        LocalTime result = OffsetDateTimeConversions.toLocalTime(fromString, converter);
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000), result);

        // 2. Convert from an OffsetDateTime – the offset is ignored, only the time‑of‑day is kept
        OffsetDateTime fromOffsetDateTime = OffsetDateTime.of(
                2022, 1, 2,
                15, 45, 30, 123_456_789,
                ZoneOffset.ofHours(2));
        result = OffsetDateTimeConversions.toLocalTime(fromOffsetDateTime, converter);
        assertEquals(LocalTime.of(15, 45, 30, 123_456_789), result);

        // 3. Convert from a LocalTime – should return the same instance (no conversion needed)
        LocalTime original = LocalTime.of(9, 8, 7, 654_321_000);
        result = OffsetDateTimeConversions.toLocalTime(original, converter);
        assertSame("When the source is already a LocalTime the same instance should be returned",
                original, result);

        // 4. Convert from null – the contract of the conversion utilities is to return null
        assertNull("Null input should produce null output", OffsetDateTimeConversions.toLocalTime(null, converter));

        // Verify that the mock Converter was never used – the method handles all supplied types itself
        Mockito.verifyNoInteractions(converter);
    }
}
