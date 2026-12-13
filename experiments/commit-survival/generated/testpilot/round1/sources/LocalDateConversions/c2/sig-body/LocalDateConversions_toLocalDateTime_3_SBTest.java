package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 * The test covers two typical input types:
 * <ul>
 *   <li>a {@code LocalDateTime} instance – the method should return the same instance</li>
 *   <li>a {@code java.util.Date} instance – the method should convert the instant to a {@code LocalDateTime}
 *       using the system default time‑zone</li>
 * </ul>
 */
public class LocalDateConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // 1. Direct LocalDateTime – should be returned unchanged
        LocalDateTime original = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        LocalDateTime resultFromLdt = LocalDateConversions.toLocalDateTime(original, null);
        assertEquals("LocalDateTime should be returned unchanged", original, resultFromLdt);

        // 2. java.util.Date – should be converted to the same instant in the system default zone
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());
        LocalDateTime resultFromDate = LocalDateConversions.toLocalDateTime(epochDate, null);
        assertEquals("Date should be converted to the correct LocalDateTime", expectedFromDate, resultFromDate);
    }
}
