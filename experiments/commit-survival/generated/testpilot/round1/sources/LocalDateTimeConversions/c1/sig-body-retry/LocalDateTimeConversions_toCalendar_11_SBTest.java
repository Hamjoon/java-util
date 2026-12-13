package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toCalendar_11_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a LocalDateTime and a mocked Converter that supplies a known TimeZone (UTC)
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Mock the Converter and its options.  The library expects the options to return a
        // java.time.ZoneId for the time‑zone, so we provide ZoneId.of("UTC").
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(ZoneId.of("UTC"));

        // Act – invoke the method under test
        Calendar calendar = LocalDateTimeConversions.toCalendar(ldt, converter);

        // Assert – the Calendar should use the UTC time‑zone supplied by the Converter
        assertEquals("Calendar time‑zone must be UTC", utc, calendar.getTimeZone());

        // Compute the expected epoch‑millis for the same LocalDateTime in UTC
        long expectedMillis = ldt.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();

        // The Calendar should hold the same instant
        assertEquals("Calendar instant must match expected epoch millis",
                     expectedMillis, calendar.getTimeInMillis());

        // Additional field checks (year, month, day, hour, minute, second) to guarantee correct conversion
        assertEquals(2020, calendar.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, calendar.get(Calendar.MONTH)); // months are zero‑based
        assertEquals(2, calendar.get(Calendar.DAY_OF_MONTH));
        assertEquals(3, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals(4, calendar.get(Calendar.MINUTE));
        assertEquals(5, calendar.get(Calendar.SECOND));
    }
}
