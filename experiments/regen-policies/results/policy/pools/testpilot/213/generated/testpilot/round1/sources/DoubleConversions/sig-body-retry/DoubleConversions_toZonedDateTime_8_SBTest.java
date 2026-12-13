package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed an {@link Instant} directly, which caused a
 * {@code ClassCastException} because {@code DoubleConversions.toZonedDateTime}
 * expects a {@code Double} (epoch seconds) as its source value.
 *
 * This fixed version supplies a {@code Double} representing the epoch‑second
 * value of the {@code Instant} and verifies that the conversion respects the
 * {@link ConverterOptions#getZoneId()} supplied by the mocked {@link Converter}.
 */
public class DoubleConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – an Instant that will be the source value, expressed as a Double (epoch seconds)
        Instant sourceInstant = Instant.parse("2023-01-01T12:00:00Z");
        Double sourceAsDouble = (double) sourceInstant.getEpochSecond(); // Double expected by the method

        // Mock a Converter that supplies a specific ZoneId via its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(expectedZone);

        // Act – invoke the method under test
        ZonedDateTime result = DoubleConversions.toZonedDateTime(sourceAsDouble, mockConverter);

        // Assert – the result must be the source instant at the expected zone
        ZonedDateTime expected = sourceInstant.atZone(expectedZone);
        assertEquals("ZonedDateTime should match the expected value", expected, result);
        assertThat("ZoneId should be the one supplied by the ConverterOptions",
                result.getZone(), Matchers.is(expectedZone));
    }
}
