package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests the {@code CalendarConversions#create(long, Converter)} method.
 */
public class CalendarConversions_create_15_SBTest {

    @Test
    public void testCreate() {
        // Arrange
        long epochMilli = 1622548800000L; // 2021‑06‑01T12:00:00Z
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Mock the Converter and its options to return the desired TimeZone
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(utc);

        // Act
        Calendar cal = CalendarConversions.create(epochMilli, converter);

        // Assert
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Calendar should use the TimeZone supplied by the Converter",
                     utc, cal.getTimeZone());
        assertEquals("Calendar should be set to the supplied epoch milliseconds",
                     epochMilli, cal.getTimeInMillis());
    }
}
