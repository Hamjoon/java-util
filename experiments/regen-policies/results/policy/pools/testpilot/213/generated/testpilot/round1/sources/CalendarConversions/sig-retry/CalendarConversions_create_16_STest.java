package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#create(long, Converter)}.
 */
public class CalendarConversions_create_16_STest {

    @Test
    public void testCreate() {
        // Arrange – a known epoch millisecond value and a mock Converter that returns a Date
        long epochMilli = 1_609_459_200_123L; // 2021‑01‑01T00:00:00.123Z
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expectedDate = new Date(epochMilli);
        Mockito.when(mockConverter.convert(epochMilli, Date.class)).thenReturn(expectedDate);

        // CalendarConversions.create(...) also calls converter.getOptions().getTimeZone(),
        // so we need to stub getOptions() to avoid a NullPointerException.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        Calendar result = CalendarConversions.create(epochMilli, mockConverter);

        // Assert – the Calendar is not null, holds the expected time, and the converter was used exactly once
        assertNotNull("The returned Calendar should not be null", result);
        assertEquals("Calendar time should match the Date supplied by the Converter",
                expectedDate.getTime(), result.getTimeInMillis());

        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(epochMilli, Date.class);
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getTimeZone();
    }
}
