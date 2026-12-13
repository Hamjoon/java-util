package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.Date;
import java.time.ZoneId;
import java.time.Instant;

import static org.junit.Assert.*;

public class StringConversions_toLocalDateTime_30_STest {

    @Test
    public void testToLocalDateTime() {
        // 1. Null input should return null (regardless of converter)
        assertNull(StringConversions.toLocalDateTime(null, null));

        // 2. Converting a LocalDateTime should return the same instance
        LocalDateTime now = LocalDateTime.now();
        assertSame(now, StringConversions.toLocalDateTime(now, null));

        // 3. Converting a well‑formed ISO‑8601 string
        String iso = "2023-08-15T12:34:56";
        LocalDateTime expected = LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56);
        LocalDateTime fromString = StringConversions.toLocalDateTime(iso, null);
        assertEquals(expected, fromString);

        // 4. Converting a java.util.Date (using the system default zone)
        //    The expected LocalDateTime is derived from the same instant.
        Date date = Date.from(Instant.parse("2023-08-15T12:34:56Z"));
        LocalDateTime fromDate = StringConversions.toLocalDateTime(date, null);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(expectedFromDate, fromDate);
    }
}
