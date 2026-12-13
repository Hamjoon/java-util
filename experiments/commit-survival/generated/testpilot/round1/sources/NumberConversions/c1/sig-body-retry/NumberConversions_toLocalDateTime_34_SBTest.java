package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;

public class NumberConversions_toLocalDateTime_34_SBTest {

    @Test
    public void testToLocalDateTime() {
        // The library provides a default Converter implementation.
        // The Converter constructor now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();          // default options
        Converter converter = new Converter(options);               // create the converter

        // 1. java.util.Date -> LocalDateTime (system default zone)
        Date date = Date.from(Instant.parse("2023-03-15T10:20:30Z"));
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals("Date conversion failed", expectedFromDate,
                NumberConversions.toLocalDateTime(date, converter));

        // 2. LocalDateTime -> LocalDateTime (identity)
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 12, 34, 56);
        assertEquals("LocalDateTime conversion failed", ldt,
                NumberConversions.toLocalDateTime(ldt, converter));

        // 3. ZonedDateTime -> LocalDateTime (zone stripped)
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
        assertEquals("ZonedDateTime conversion failed", expectedFromZdt,
                NumberConversions.toLocalDateTime(zdt, converter));

        // 4. ISO‑8601 String -> LocalDateTime
        String isoString = "2020-02-29T08:15:00";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("String conversion failed", expectedFromString,
                NumberConversions.toLocalDateTime(isoString, converter));

        // 5. Long epoch milliseconds -> LocalDateTime (system default zone)
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        LocalDateTime expectedFromLong = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        assertEquals("Long (epoch millis) conversion failed", expectedFromLong,
                NumberConversions.toLocalDateTime(epochMillis, converter));
    }
}
