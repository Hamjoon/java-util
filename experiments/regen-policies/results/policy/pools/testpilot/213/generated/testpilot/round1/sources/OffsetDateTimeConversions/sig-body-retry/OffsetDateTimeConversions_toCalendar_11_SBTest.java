package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.TimeZone;

/* Added imports for the missing types */
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;

/**
 * Tests the {@code OffsetDateTimeConversions.toCalendar(Object, Converter)} method.
 * The test verifies that the returned {@link Calendar} uses the {@link TimeZone}
 * supplied by the {@link Converter}'s options and that the millisecond value
 * is correctly set based on the supplied source object.
 */
public class OffsetDateTimeConversions_toCalendar_11_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange ------------------------------------------------------------
        // Create a mock Converter that returns a mock Options object.
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(utc);

        // Use a known epoch‑millisecond value that toLong can handle directly.
        // The OffsetDateTimeConversions.toLong implementation treats a Long
        // argument as the epoch millisecond value.
        Long epochMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z

        // Act ----------------------------------------------------------------
        Calendar result = OffsetDateTimeConversions.toCalendar(epochMillis, mockConverter);

        // Assert -------------------------------------------------------------
        assertNotNull("The returned Calendar should not be null", result);
        assertEquals("Calendar should use the TimeZone supplied by the Converter",
                     utc, result.getTimeZone());
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                     epochMillis.longValue(), result.getTimeInMillis());
    }
}
