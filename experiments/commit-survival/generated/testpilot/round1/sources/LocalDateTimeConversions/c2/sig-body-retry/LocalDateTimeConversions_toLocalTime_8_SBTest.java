package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLocalTime_8_SBTest {

    @Test
    public void testToLocalTime() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. From a LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 15, 30, 45, 123_000_000);
        LocalTime expectedTime = LocalTime.of(15, 30, 45, 123_000_000);
        LocalTime resultFromLdt = LocalDateTimeConversions.toLocalTime(ldt, converter);
        assertEquals("LocalTime extracted from LocalDateTime should match", expectedTime, resultFromLdt);

        // 2. From a String representation (ISO_LOCAL_DATE_TIME)
        String isoString = "2023-01-02T08:15:20";
        LocalTime expectedFromString = LocalTime.of(8, 15, 20);
        LocalTime resultFromString = LocalDateTimeConversions.toLocalTime(isoString, converter);
        assertEquals("LocalTime extracted from ISO string should match", expectedFromString, resultFromString);

        // 3. From a java.util.Date (interpreted in the system default zone)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 5, 22, 45, 10, 0, ZoneId.systemDefault());
        Instant instant = zdt.toInstant();
        Date date = Date.from(instant);
        LocalTime expectedFromDate = LocalTime.of(22, 45, 10);
        LocalTime resultFromDate = LocalDateTimeConversions.toLocalTime(date, converter);
        assertEquals("LocalTime extracted from java.util.Date should match", expectedFromDate, resultFromDate);
    }
}
