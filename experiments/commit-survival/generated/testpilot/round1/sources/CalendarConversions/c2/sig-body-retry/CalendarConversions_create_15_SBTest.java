package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_create_15_SBTest {

    @Test
    public void testCreate() {
        // Arrange – a known epoch millisecond and a specific time‑zone supplied by a mocked Converter
        final long epochMilli = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        final TimeZone expectedTimeZone = TimeZone.getTimeZone("America/New_York");

        // Mock the Converter hierarchy: Converter → Options → TimeZone
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(expectedTimeZone);

        // Act – invoke the method under test
        Calendar result = CalendarConversions.create(epochMilli, mockConverter);

        // Assert – the Calendar is correctly initialised
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar should use the time‑zone supplied by the Converter",
                     expectedTimeZone, result.getTimeZone());
        assertEquals("Calendar should represent the supplied epoch milliseconds",
                     epochMilli, result.getTimeInMillis());

        // The Calendar is cleared before the time is set – after setTimeInMillis the fields are populated
        assertTrue("YEAR field should be set after setTimeInMillis", result.isSet(Calendar.YEAR));
        assertTrue("MONTH field should be set after setTimeInMillis", result.isSet(Calendar.MONTH));
        assertTrue("DAY_OF_MONTH field should be set after setTimeInMillis", result.isSet(Calendar.DAY_OF_MONTH));

        // Verify that the Calendar instance is not the default instance (different time‑zone)
        Calendar defaultCal = Calendar.getInstance();
        assertNotEquals("The created Calendar must not share the default time‑zone",
                        defaultCal.getTimeZone(), result.getTimeZone());
    }
}
