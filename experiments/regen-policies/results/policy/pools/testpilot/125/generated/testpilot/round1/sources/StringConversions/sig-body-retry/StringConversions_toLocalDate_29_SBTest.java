package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.*;

public class StringConversions_toLocalDate_29_SBTest {

    // a reusable Converter instance – the implementation in the library is concrete,
    // so we can instantiate it directly.  It provides a non‑null options map,
    // which prevents the NPE that occurs when a null Converter is supplied.
    private static final Converter CONVERTER = new Converter();

    @Test
    public void testToLocalDate() {
        // null input should return null
        assertNull(StringConversions.toLocalDate(null, CONVERTER));

        // Direct LocalDate should be returned unchanged
        LocalDate expected = LocalDate.of(2021, 5, 20);
        assertEquals(expected, StringConversions.toLocalDate(expected, CONVERTER));

        // LocalDateTime should be converted to its date component
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        assertEquals(expected, StringConversions.toLocalDate(ldt, CONVERTER));

        // ZonedDateTime should be converted to its date component
        ZonedDateTime zdt = ZonedDateTime.of(ldt, ZoneId.of("UTC"));
        assertEquals(expected, StringConversions.toLocalDate(zdt, CONVERTER));

        // java.util.Date (which is an instant) should be converted to the same date in UTC
        Date utilDate = Date.from(zdt.toInstant());
        assertEquals(expected, StringConversions.toLocalDate(utilDate, CONVERTER));

        // ISO‑8601 date string should be parsed correctly
        assertEquals(expected, StringConversions.toLocalDate("2021-05-20", CONVERTER));

        // ISO‑8601 date‑time string (with zone) should be parsed and the date part returned
        assertEquals(expected, StringConversions.toLocalDate("2021-05-20T15:30:00Z", CONVERTER));
    }
}
