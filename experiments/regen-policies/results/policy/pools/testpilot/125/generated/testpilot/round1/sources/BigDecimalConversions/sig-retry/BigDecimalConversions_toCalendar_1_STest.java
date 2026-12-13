package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toCalendar(Object, Converter)}.
 */
public class BigDecimalConversions_toCalendar_1_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch millisecond value (2021‑01‑01T00:00:00Z)
        BigDecimal epochMillis = new BigDecimal("1609459200000");

        // A mock Converter – the method under test reads the ConverterOptions to obtain a TimeZone.
        // We therefore need to stub getOptions() and getTimeZone() to avoid a NullPointerException.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());

        // Act: convert the BigDecimal to a Calendar
        Calendar result = BigDecimalConversions.toCalendar(epochMillis, mockConverter);

        // Assert: the Calendar represents the same instant in time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time (ms) should match the input value",
                epochMillis.longValue(), result.getTimeInMillis());

        // Additionally verify that the Calendar has a non‑null time‑zone (the default one we supplied)
        assertNotNull("Calendar time zone should not be null", result.getTimeZone());

        // Verify that the converter was only used to obtain its options (no other interactions)
        Mockito.verify(mockConverter).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
