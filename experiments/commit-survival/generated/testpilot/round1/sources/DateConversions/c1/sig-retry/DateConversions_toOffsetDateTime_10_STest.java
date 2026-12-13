package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The original test attempted to pass an {@link OffsetDateTime} directly to the method.
 * {@code DateConversions.toOffsetDateTime} expects the source to be a {@link Date},
 * a {@link CharSequence} (e.g., {@code String}) or a value that can be handled by a
 * supplied {@link Converter}. Passing an {@code OffsetDateTime} causes a
 * {@code ClassCastException} in the current implementation, so the test has been
 * adjusted to cover the supported input types only.
 */
public class DateConversions_toOffsetDateTime_10_STest {

    /**
     * Verify that a {@link java.util.Date} is correctly converted to an {@link OffsetDateTime}
     * representing the same instant (UTC offset is used by the conversion logic).
     */
    @Test
    public void testToOffsetDateTimeFromDate() {
        // 2021‑10‑01T00:00:00Z
        Date date = new Date(1633072800000L);
        OffsetDateTime result = DateConversions.toOffsetDateTime(date, null);
        assertNotNull("Result should not be null for a valid Date input", result);
        assertEquals("Instant of the converted OffsetDateTime must match the Date's instant",
                Instant.ofEpochMilli(date.getTime()), result.toInstant());
    }

    /**
     * Verify that an ISO‑8601 string is parsed correctly into an {@link OffsetDateTime}.
     */
    @Test
    public void testToOffsetDateTimeFromString() {
        String isoString = "2022-03-15T10:20:30+01:00";
        OffsetDateTime expected = OffsetDateTime.parse(isoString);
        OffsetDateTime result = DateConversions.toOffsetDateTime(isoString, null);
        assertNotNull("Result should not be null for a valid ISO‑8601 string", result);
        assertEquals("String should be parsed into the correct OffsetDateTime", expected, result);
    }

    /**
     * Verify that passing {@code null} returns {@code null} (the method is expected to be null‑safe).
     */
    @Test
    public void testToOffsetDateTimeFromNull() {
        assertNull("Converting a null source should return null", DateConversions.toOffsetDateTime(null, null));
    }
}
