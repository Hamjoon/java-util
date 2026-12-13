package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.util.Date} directly to the method,
 * which caused a {@code ClassCastException} because the implementation casts the
 * supplied object to {@link Number} before handling it.  The method is designed to
 * accept a {@link Number} that represents epoch‑millis, so the test now supplies the
 * epoch‑millis value extracted from the {@code Date} instance.
 */
public class NumberConversions_toLocalDateTime_35_STest {

    @Test
    public void testToLocalDateTime() {
        // -------------------------------------------------
        // 1. Convert a java.util.Date instance (via epoch‑millis)
        // -------------------------------------------------
        // 2021‑10‑01T00:00:00Z expressed as epoch‑millis
        Date date = new Date(1633072800000L);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());

        // The Converter argument is not used by the implementation for Number,
        // but we must supply a non‑null instance.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Pass the epoch‑millis (a Long) instead of the Date itself.
        LocalDateTime actualFromDate = NumberConversions.toLocalDateTime(date.getTime(), dummyConverter);

        assertEquals("Conversion from java.util.Date (via epoch‑millis) should yield the same instant",
                expectedFromDate, actualFromDate);

        // -------------------------------------------------
        // 2. Convert a Long representing epoch‑millis
        // -------------------------------------------------
        Long epochMillis = 1633072800000L;
        LocalDateTime expectedFromLong = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());

        LocalDateTime actualFromLong = NumberConversions.toLocalDateTime(epochMillis, dummyConverter);

        assertEquals("Conversion from Long epoch‑millis should yield the correct LocalDateTime",
                expectedFromLong, actualFromLong);
    }
}
