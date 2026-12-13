package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CalendarConversions_create_15_SBTest {

    @Test
    public void testCreate() {
        // Arrange – a known epoch‑millis and a specific time‑zone
        long epochMilli = 1622548800000L; // 2021‑06‑01T12:00:00Z
        TimeZone expectedTimeZone = TimeZone.getTimeZone("America/New_York");

        // Mock the Options object that the Converter returns
        Options mockOptions = mock(Options.class);
        when(mockOptions.getTimeZone()).thenReturn(expectedTimeZone);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        Calendar result = CalendarConversions.create(epochMilli, mockConverter);

        // Assert – the Calendar should use the supplied TimeZone and epoch value
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar should have the Converter's TimeZone",
                     expectedTimeZone, result.getTimeZone());
        assertEquals("Calendar should represent the supplied epoch milliseconds",
                     epochMilli, result.getTimeInMillis());
    }
}
