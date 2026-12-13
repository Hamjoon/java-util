package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toCalendar_1_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange
        BigDecimal seconds = new BigDecimal("123.456"); // 123.456 seconds
        long expectedMillis = seconds.multiply(new BigDecimal(1000)).longValue(); // 123456 ms

        // Mock an Options instance that returns a known TimeZone (UTC)
        Options mockOptions = mock(Options.class);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Mock the Converter to return the mocked Options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act
        Calendar result = BigDecimalConversions.toCalendar(seconds, mockConverter);

        // Assert
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should contain the expected milliseconds since epoch",
                expectedMillis, result.getTimeInMillis());
        assertEquals("Calendar should use the TimeZone supplied by the Converter's Options",
                TimeZone.getTimeZone("UTC"), result.getTimeZone());
    }
}

/**
 * Minimal stub of the {@code Options} class required for the test compilation.
 * The real library provides a richer implementation; this stub supplies only
 * the {@code getTimeZone()} method that the {@code BigDecimalConversions.toCalendar}
 * implementation uses.
 */
class Options {
    public TimeZone getTimeZone() {
        return TimeZone.getDefault();
    }
}
