package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDate(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} and a {@code java.util.Date}
 * directly to {@code toLocalDate}.  The implementation expects an {@code OffsetDateTime}
 * (or a value that a {@link Converter} can turn into one).  Because the test supplied
 * {@code null} for the {@code Converter}, a {@code ClassCastException} was thrown.
 *
 * This fixed version converts the inputs to {@code OffsetDateTime} before invoking
 * {@code toLocalDate}, keeping the original intent of the test while satisfying the
 * method contract.
 */
public class OffsetDateTimeConversions_toLocalDate_4_SBTest {

    @Test
    public void testToLocalDate() {
        // 1. ISO‑8601 string with offset – parse to OffsetDateTime first.
        String isoString = "2023-05-10T15:30:00+02:00";
        OffsetDateTime parsedOffset = OffsetDateTime.parse(isoString);
        LocalDate expectedFromString = LocalDate.of(2023, 5, 10);
        LocalDate actualFromString = OffsetDateTimeConversions.toLocalDate(parsedOffset, null);
        assertEquals("ISO string conversion failed", expectedFromString, actualFromString);

        // 2. Direct OffsetDateTime instance – the date component must be extracted.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        LocalDate expectedFromOffset = LocalDate.of(2021, 12, 31);
        LocalDate actualFromOffset = OffsetDateTimeConversions.toLocalDate(offsetDateTime, null);
        assertEquals("OffsetDateTime conversion failed", expectedFromOffset, actualFromOffset);

        // 3. java.util.Date – convert to an OffsetDateTime at UTC before conversion.
        Instant instant = Instant.parse("2022-01-15T10:00:00Z");
        Date date = Date.from(instant);
        OffsetDateTime dateAsOffset = instant.atOffset(ZoneOffset.UTC);
        LocalDate expectedFromDate = LocalDate.of(2022, 1, 15);
        LocalDate actualFromDate = OffsetDateTimeConversions.toLocalDate(dateAsOffset, null);
        assertEquals("java.util.Date conversion failed", expectedFromDate, actualFromDate);
    }
}
