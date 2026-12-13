package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link BigDecimalConversions#toLocalDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a BigDecimal that represents epoch seconds with a fractional part.
        // 1609459200 seconds = 2021‑01‑01T00:00:00Z
        // Fractional part .123456789 should become 123 456 789 nanoseconds.
        BigDecimal epochWithNanos = new BigDecimal("1609459200.123456789");

        // A mock Converter – the method under test does not need to call it for this path,
        // but the signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the convert method just in case the implementation tries to call it.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenThrow(new IllegalStateException("Should not be called for numeric conversion"));

        // The conversion routine also asks the Converter for its options to obtain a ZoneId.
        // Provide a mock options object that returns the system default ZoneId.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the conversion.
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(epochWithNanos, mockConverter);

        // Expected LocalDateTime built using the same epoch‑second / nanos logic and the
        // system default time‑zone (the implementation uses ZoneId.systemDefault()).
        Instant expectedInstant = Instant.ofEpochSecond(1609459200L, 123_456_789);
        LocalDateTime expected = LocalDateTime.ofInstant(expectedInstant, ZoneId.systemDefault());

        // Assert – the conversion yields the expected date‑time.
        assertThat("Converted LocalDateTime does not match expected value",
                result, Matchers.equalTo(expected));

        // Additional sanity checks:
        assertNotNull("Result should not be null", result);
        assertEquals("Year component mismatch", 2021, result.getYear());
        assertEquals("Month component mismatch", 1, result.getMonthValue());
        assertEquals("Day component mismatch", 1, result.getDayOfMonth());
        assertEquals("Hour component mismatch", 0, result.getHour());
        assertEquals("Minute component mismatch", 0, result.getMinute());
        assertEquals("Second component mismatch", 0, result.getSecond());
        assertEquals("Nanosecond component mismatch", 123_456_789, result.getNano());

        // Verify that the mock Converter was never used for conversion.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
