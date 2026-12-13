package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toLocalDate(Object, Converter)}.
 */
public class InstantConversions_toLocalDate_14_STest {

    @Test
    public void testToLocalDate() {
        // Create a mock Converter – the method under test does not rely on it for the
        // built‑in types we are exercising, but the signature requires a non‑null value.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from an Instant (UTC) – should yield the same calendar date.
        Instant instant = Instant.parse("2023-08-15T12:34:56Z");
        LocalDate fromInstant = InstantConversions.toLocalDate(instant, mockConverter);
        assertEquals(LocalDate.of(2023, 8, 15), fromInstant);

        // 2. Convert from a java.util.Date – the epoch milli is the same as the Instant above.
        Date date = Date.from(instant);
        LocalDate fromDate = InstantConversions.toLocalDate(date, mockConverter);
        assertEquals(LocalDate.of(2023, 8, 15), fromDate);

        // 3. Convert from a String that matches ISO‑8601 local date format.
        String isoDate = "2021-12-31";
        LocalDate fromString = InstantConversions.toLocalDate(isoDate, mockConverter);
        assertEquals(LocalDate.of(2021, 12, 31), fromString);

        // 4. Convert from an existing LocalDate – should return the same instance (or an equal one).
        LocalDate original = LocalDate.of(1999, 1, 1);
        LocalDate fromLocalDate = InstantConversions.toLocalDate(original, mockConverter);
        assertEquals(original, fromLocalDate);

        // 5. Convert from a java.sql.Timestamp (subclass of java.util.Date) – should also work.
        java.sql.Timestamp timestamp = java.sql.Timestamp.from(instant);
        LocalDate fromTimestamp = InstantConversions.toLocalDate(timestamp, mockConverter);
        assertEquals(LocalDate.of(2023, 8, 15), fromTimestamp);

        // 6. Convert from a java.time.LocalDateTime – the date part should be extracted.
        java.time.LocalDateTime ldt = java.time.LocalDateTime.of(2022, 5, 10, 23, 59);
        LocalDate fromLdt = InstantConversions.toLocalDate(ldt, mockConverter);
        assertEquals(LocalDate.of(2022, 5, 10), fromLdt);

        // 7. Convert from a java.time.ZonedDateTime – the date in its zone should be used.
        java.time.ZonedDateTime zdt = java.time.ZonedDateTime.of(2020, 2, 29, 5, 0, 0, 0, ZoneId.of("UTC"));
        LocalDate fromZdt = InstantConversions.toLocalDate(zdt, mockConverter);
        assertEquals(LocalDate.of(2020, 2, 29), fromZdt);

        // 8. Null input should return null (the method is expected to be null‑safe).
        assertNull(InstantConversions.toLocalDate(null, mockConverter));
    }
}
