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

public class CalendarConversions_create_15_STest {

    @Test
    public void testCreate() {
        // Arrange: a known epoch millisecond value
        long epochMilli = 1_622_548_800_123L; // arbitrary but fixed

        // Create a mock Converter that will be used by CalendarConversions.create
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the mock: when asked to convert the epoch value to a Date,
        // it returns a Date instance representing the same instant.
        Mockito.when(mockConverter.convert(epochMilli, Date.class))
               .thenReturn(new Date(epochMilli));

        // CalendarConversions.create also calls converter.getOptions().getTimeZone(),
        // so we must provide a non‑null options object.
        ConverterOptions options = new ConverterOptions();
        options.setTimeZone(TimeZone.getDefault());   // any non‑null TimeZone is fine
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Act: invoke the method under test
        Calendar result = CalendarConversions.create(epochMilli, mockConverter);

        // Assert: the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(epochMilli, Date.class);

        // Assert: the returned Calendar is not null and reflects the supplied epoch milliseconds
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                     epochMilli, result.getTimeInMillis());
    }
}
