package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Year;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toYear_15_STest {

    @Test
    public void testToYear() {
        // a real Converter instance is required – the conversion utilities expect a non‑null
        // Converter so they can obtain configuration options (e.g. locale, time‑zone, etc.).
        Converter converter = new Converter();

        // 1. Convert from a ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        Year fromZdt = ZonedDateTimeConversions.toYear(zdt, converter);
        assertEquals(Year.of(2021), fromZdt);

        // 2. Convert from a String representation of a year
        Year fromString = ZonedDateTimeConversions.toYear("1999", converter);
        assertEquals(Year.of(1999), fromString);

        // 3. Convert from a java.util.Date (should use the instant's year)
        Date date = Date.from(zdt.toInstant());
        Year fromDate = ZonedDateTimeConversions.toYear(date, converter);
        assertEquals(Year.of(2021), fromDate);

        // 4. Convert from a Number (epoch seconds) – should resolve to the same year as the ZonedDateTime
        long epochSeconds = zdt.toInstant().getEpochSecond();
        Year fromNumber = ZonedDateTimeConversions.toYear(epochSeconds, converter);
        assertEquals(Year.of(2021), fromNumber);
    }
}
