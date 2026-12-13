package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_STest {

    /**
     * 1. Convert a numeric epoch‑millisecond value.
     * The method should treat the number as an instant at UTC.
     */
    @Test
    public void testToOffsetDateTimeFromNumber() {
        long epochMillis = 1_640_995_200_000L; // 2022-01-01T00:00:00Z
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        OffsetDateTime actual   = NumberConversions.toOffsetDateTime(epochMillis, null);
        assertEquals("Number (epoch‑millis) conversion failed", expected, actual);
    }

    /**
     * 2. Convert a {@link LocalDateTime}.
     * The method should treat it as a date‑time at UTC.
     */
    @Test
    public void testToOffsetDateTimeFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 15, 10, 30, 45);
        OffsetDateTime expected = ldt.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual   = NumberConversions.toOffsetDateTime(ldt, null);
        assertEquals("LocalDateTime conversion (UTC) failed", expected, actual);
    }

    /**
     * 3. Pass an existing {@link OffsetDateTime}.
     * The same value (or an equal one) should be returned.
     */
    @Test
    public void testToOffsetDateTimeFromOffsetDateTime() {
        OffsetDateTime original = OffsetDateTime.of(2023, 3, 10, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        OffsetDateTime result   = NumberConversions.toOffsetDateTime(original, null);
        assertEquals("OffsetDateTime should be returned unchanged", original, result);
    }

    /**
     * 4. Convert a {@link java.util.Date}.
     * It should be interpreted as an instant at UTC.
     */
    @Test
    public void testToOffsetDateTimeFromDate() {
        Date date = new Date(1_640_995_200_000L); // 2022-01-01T00:00:00Z
        OffsetDateTime expected = OffsetDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
        OffsetDateTime actual   = NumberConversions.toOffsetDateTime(date, null);
        assertEquals("Date conversion to OffsetDateTime failed", expected, actual);
    }
}
