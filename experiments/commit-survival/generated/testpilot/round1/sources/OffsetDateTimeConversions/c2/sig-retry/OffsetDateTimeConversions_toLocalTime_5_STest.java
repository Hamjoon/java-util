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
 *
 * The {@code toLocalTime} conversion method is designed to handle the following source types:
 * <ul>
 *   <li>{@link OffsetDateTime} – the offset is ignored, only the time‑of‑day is kept</li>
 *   <li>{@link LocalTime} – the same instance is returned</li>
 *   <li>{@code null} – returns {@code null}</li>
 * </ul>
 *
 * It does <strong>not</strong> accept a {@link String} directly; such a conversion is performed by
 * other conversion utilities. Therefore the test only covers the supported source types.
 */
public class OffsetDateTimeConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the method under test should not need it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert from an OffsetDateTime – the offset is ignored, only the time‑of‑day is kept
        OffsetDateTime fromOffsetDateTime = OffsetDateTime.of(
                2022, 1, 2,
                15, 45, 30, 123_456_789,
                ZoneOffset.ofHours(2));
        LocalTime result = OffsetDateTimeConversions.toLocalTime(fromOffsetDateTime, converter);
        assertEquals(LocalTime.of(15, 45, 30, 123_456_789), result);

        // 2. Convert from a LocalTime – should return the same instance (no conversion needed)
        LocalTime original = LocalTime.of(9, 8, 7, 654_321_000);
        result = OffsetDateTimeConversions.toLocalTime(original, converter);
        assertSame("When the source is already a LocalTime the same instance should be returned",
                original, result);

        // 3. Convert from null – the contract of the conversion utilities is to return null
        assertNull("Null input should produce null output",
                OffsetDateTimeConversions.toLocalTime(null, converter));

        // Verify that the mock Converter was never used – the method handles all supplied types itself
        Mockito.verifyNoInteractions(converter);
    }
}
