package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.time.Instant;
import java.util.Collections;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // Create a mock Converter that safely handles the getOptions() call.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // ----- 1. Pass a java.util.Date (no converter needed) -----
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        Calendar calFromDate = DateConversions.toCalendar(date, mockConverter);
        assertNotNull("Calendar should not be null when converting a Date", calFromDate);
        assertEquals("Calendar time should match the Date time",
                date.getTime(), calFromDate.getTimeInMillis());

        // ----- 2. Pass a Long representing epoch milliseconds (no converter needed) -----
        Long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Calendar calFromLong = DateConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null when converting a Long", calFromLong);
        assertEquals("Calendar time should match the epoch milliseconds",
                epochMillis.longValue(), calFromLong.getTimeInMillis());

        // ----- 3. Pass a String that requires the Converter to turn into a Date -----
        String isoString = "2022-12-31T23:59:59Z";
        Date parsedDate = Date.from(Instant.parse(isoString));

        // Configure the mock: when asked to convert the String to Date, return the parsed Date.
        Mockito.when(mockConverter.convert(isoString, Date.class)).thenReturn(parsedDate);

        Calendar calFromString = DateConversions.toCalendar(isoString, mockConverter);
        assertNotNull("Calendar should not be null when converting a String via Converter", calFromString);
        assertEquals("Calendar time should match the Date produced by the Converter",
                parsedDate.getTime(), calFromString.getTimeInMillis());

        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, Date.class);
    }
}
