package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDate_4_SBTest {

    @Test
    public void testToLocalDate() {
        // 1. ISO‑8601 string with offset – should yield the date part only.
        String isoString = "2023-05-10T15:30:00+02:00";
        LocalDate expectedFromString = LocalDate.of(2023, 5, 10);
        LocalDate actualFromString = OffsetDateTimeConversions.toLocalDate(isoString, null);
        assertEquals("ISO string conversion failed", expectedFromString, actualFromString);

        // 2. Direct OffsetDateTime instance – the date component must be extracted.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        LocalDate expectedFromOffset = LocalDate.of(2021, 12, 31);
        LocalDate actualFromOffset = OffsetDateTimeConversions.toLocalDate(offsetDateTime, null);
        assertEquals("OffsetDateTime conversion failed", expectedFromOffset, actualFromOffset);

        // 3. java.util.Date – conversion should respect the instant (UTC) and return the correct LocalDate.
        Instant instant = Instant.parse("2022-01-15T10:00:00Z");
        Date date = Date.from(instant);
        LocalDate expectedFromDate = LocalDate.of(2022, 1, 15);
        LocalDate actualFromDate = OffsetDateTimeConversions.toLocalDate(date, null);
        assertEquals("java.util.Date conversion failed", expectedFromDate, actualFromDate);
    }
}
