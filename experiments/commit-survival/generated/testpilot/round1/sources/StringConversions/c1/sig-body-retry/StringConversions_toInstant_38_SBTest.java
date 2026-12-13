package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toInstant(Object, Converter)}.
 *
 * The original test attempted to pass an {@link Instant} directly to
 * {@code StringConversions.toInstant}.  The current implementation of
 * {@code toInstant} expects the supplied object to be either a
 * {@link String}, {@link java.util.Date}, or {@link java.time.ZonedDateTime}
 * and will cast the argument to {@code String} when parsing.  Supplying an
 * {@code Instant} therefore results in a {@code ClassCastException}.
 *
 * This fixed test removes the unsupported {@code Instant} case and verifies
 * the supported conversion paths.
 */
public class StringConversions_toInstant_38_SBTest {

    @Test
    public void testToInstant() {
        // a mock Converter – the implementation of toInstant does not depend on it for the
        // types we are exercising, but the method signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // 1. ZonedDateTime input – should be converted to its Instant representation.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC);
        assertEquals(zdt.toInstant(), StringConversions.toInstant(zdt, converter));

        // 2. java.util.Date input – should be converted to the same Instant.
        Date date = new Date(1_600_000_000_000L); // corresponds to 2020‑09‑13T12:26:40Z
        assertEquals(date.toInstant(), StringConversions.toInstant(date, converter));

        // 3. ISO‑8601 string input – should be parsed to the correct Instant.
        String iso = "2023-05-10T12:30:45Z";
        assertEquals(Instant.parse(iso), StringConversions.toInstant(iso, converter));

        // 4. Null input – should return null.
        assertNull(StringConversions.toInstant(null, converter));
    }
}
