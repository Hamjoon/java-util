package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class CalendarConversions_toYear_17_SBTest {

    @Test
    public void testToYear() {
        // -------------------------------------------------
        // Scenario 1: UTC zone – the year should match the calendar year.
        // -------------------------------------------------
        Calendar utcCal = new GregorianCalendar(java.util.TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.MAY, 15, 10, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);

        Converter mockConverter = Mockito.mock(Converter.class);
        Options utcOptions = new Options(ZoneId.of("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(utcOptions);

        Year resultYearUtc = CalendarConversions.toYear(utcCal, mockConverter);
        assertEquals(Year.of(2023), resultYearUtc);

        // -------------------------------------------------
        // Scenario 2: Zone that shifts the local date to the previous year.
        // 2023‑01‑01 01:00 UTC is 2022‑12‑31 20:00 in America/New_York,
        // so the resulting Year should be 2022.
        // -------------------------------------------------
        Calendar utcCalEdge = new GregorianCalendar(java.util.TimeZone.getTimeZone("UTC"));
        utcCalEdge.set(2023, Calendar.JANUARY, 1, 1, 0, 0);
        utcCalEdge.set(Calendar.MILLISECOND, 0);

        Options nyOptions = new Options(ZoneId.of("America/New_York"));
        Mockito.when(mockConverter.getOptions()).thenReturn(nyOptions);

        Year resultYearShifted = CalendarConversions.toYear(utcCalEdge, mockConverter);
        assertEquals(Year.of(2022), resultYearShifted);
    }
}

/**
 * Minimal stub of the missing {@code Options} class required for the test.
 * It only provides the {@code getZoneId()} method used by {@link CalendarConversions}.
 */
class Options {
    private final ZoneId zoneId;

    Options(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    public ZoneId getZoneId() {
        return zoneId;
    }
}
