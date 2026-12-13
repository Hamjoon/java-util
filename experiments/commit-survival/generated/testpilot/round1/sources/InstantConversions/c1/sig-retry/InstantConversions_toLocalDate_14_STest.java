package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link InstantConversions#toLocalDate(Object, Converter)}.
 *
 * The original test attempted to pass a {@link LocalDate} directly to the conversion
 * method, but {@code InstantConversions.toLocalDate(...)} expects a value that can be
 * interpreted as an {@link Instant} (e.g., {@code Instant}, {@code Date}, {@code Long},
 * etc.). Passing a {@code LocalDate} therefore results in a {@code ClassCastException}
 * inside the method. The test has been adjusted to only exercise the supported input
 * types and to verify that the conversion respects the default time‑zone.
 */
public class InstantConversions_toLocalDate_14_STest {

    @Test
    public void testToLocalDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // A mock Converter – the current implementation of toLocalDate does not invoke it,
            // but the method signature requires a non‑null instance.
            Converter converter = Mockito.mock(Converter.class);

            // 1. Convert an Instant to a LocalDate using the system default zone (UTC)
            Instant instant = Instant.parse("2023-03-15T10:15:30Z");
            LocalDate fromInstant = InstantConversions.toLocalDate(instant, converter);
            assertEquals("Instant should be converted to the correct LocalDate in UTC",
                    LocalDate.of(2023, 3, 15), fromInstant);

            // 2. Convert a java.util.Date (which wraps an Instant) to a LocalDate
            Date date = Date.from(Instant.parse("2022-12-31T23:00:00Z"));
            LocalDate fromDate = InstantConversions.toLocalDate(date, converter);
            assertEquals("Date should be converted to the correct LocalDate in UTC",
                    LocalDate.of(2022, 12, 31), fromDate);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
