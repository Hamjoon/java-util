package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toInstant(Object, Object)}.
 *
 * The original test attempted to pass an {@link Instant} directly, which caused a
 * {@code ClassCastException} because the implementation expects a {@link LocalDate}
 * (or a {@link Date}) and casts the source accordingly. This fixed version verifies
 * the correct behavior for supported source types.
 */
public class LocalDateConversions_toInstant_1_STest {

    @Test
    public void testToInstantFromLocalDate() {
        // Convert a LocalDate (at start of day in the system default zone) to Instant
        LocalDate localDate = LocalDate.now();
        Instant expected = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

        assertEquals("LocalDate should be converted to the correct Instant",
                expected, LocalDateConversions.toInstant(localDate, null));
    }

    @Test
    public void testToInstantFromDate() {
        // java.util.Date should be converted to its equivalent Instant
        Date date = new Date();
        Instant expected = date.toInstant();

        assertEquals("java.util.Date should be converted to the correct Instant",
                expected, LocalDateConversions.toInstant(date, null));
    }

    @Test
    public void testToInstantWithNullSource() {
        // When source is null, the default value (null) should be returned
        assertNull("Null source should return the default value (null)",
                LocalDateConversions.toInstant(null, null));

        // When source is null but a non‑null default is supplied, that default should be returned
        Instant defaultInstant = Instant.now();
        assertEquals("Null source should return the supplied default value",
                defaultInstant, LocalDateConversions.toInstant(null, defaultInstant));
    }
}
