package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toDouble(Object, Converter)}.
 *
 * The original test attempted to pass an {@link Instant} directly to
 * {@code LocalDateConversions.toDouble}.  The implementation expects a
 * {@code java.time.LocalDate} (or a type that can be converted to it) and
 * therefore throws a {@code ClassCastException} when an {@code Instant}
 * is supplied with a {@code null} {@link Converter}.  The test has been
 * corrected to use only the supported input types: {@code java.util.Date}
 * and {@code java.time.LocalDateTime}.
 */
public class LocalDateConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Known epoch second value
        long epochSeconds = 1_622_548_800L; // 2021-06-01T00:00:00Z

        // 1. Pass a java.util.Date (which stores milliseconds)
        Date date = new Date(epochSeconds * 1000);
        double fromDate = LocalDateConversions.toDouble(date, null);
        assertEquals((double) epochSeconds, fromDate, 0.000001);

        // 2. Pass a LocalDateTime (treated as UTC)
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneOffset.UTC);
        double fromLdt = LocalDateConversions.toDouble(ldt, null);
        assertEquals((double) epochSeconds, fromLdt, 0.000001);
    }
}
