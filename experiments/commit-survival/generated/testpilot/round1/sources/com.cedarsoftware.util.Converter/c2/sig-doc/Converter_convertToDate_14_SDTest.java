package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_14_SDTest {

    @Test
    public void testConvertToDate() {
        // null input returns null
        assertNull(Converter.convertToDate(null));

        // java.util.Date returns the same instance (or an equal one)
        Date now = new Date();
        assertEquals(now, Converter.convertToDate(now));

        // java.sql.Date is converted to java.util.Date with same epoch millis
        java.sql.Date sqlDate = new java.sql.Date(now.getTime());
        Date fromSql = Converter.convertToDate(sqlDate);
        assertEquals(now.getTime(), fromSql.getTime());

        // java.time.Instant is converted correctly
        Instant instant = Instant.now();
        Date fromInstant = Converter.convertToDate(instant);
        assertEquals(instant.toEpochMilli(), fromInstant.getTime());

        // java.time.LocalDate is converted to the start of the day in the system default zone
        LocalDate localDate = LocalDate.of(2023, 5, 20);
        Date fromLocalDate = Converter.convertToDate(localDate);
        long expectedLocalDateMillis = localDate.atStartOfDay(ZoneId.systemDefault())
                                               .toInstant()
                                               .toEpochMilli();
        assertEquals(expectedLocalDateMillis, fromLocalDate.getTime());

        // java.time.LocalDateTime is converted using the system default zone
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 20, 15, 30, 45);
        Date fromLdt = Converter.convertToDate(ldt);
        long expectedLdtMillis = ldt.atZone(ZoneId.systemDefault())
                                   .toInstant()
                                   .toEpochMilli();
        assertEquals(expectedLdtMillis, fromLdt.getTime());

        // Long (milliseconds since epoch) is converted to Date
        Long ts = now.getTime();
        Date fromLong = Converter.convertToDate(ts);
        assertEquals(ts.longValue(), fromLong.getTime());

        // ISO‑8601 string is parsed correctly
        String iso = "2023-01-15T12:34:56Z";
        Date fromIso = Converter.convertToDate(iso);
        long expectedIsoMillis = Instant.parse(iso).toEpochMilli();
        assertEquals(expectedIsoMillis, fromIso.getTime());

        // Invalid string should cause an IllegalArgumentException
        try {
            Converter.convertToDate("not a date");
            fail("Expected IllegalArgumentException for an invalid date string");
        } catch (IllegalArgumentException ignored) {
            // expected outcome
        }
    }
}
