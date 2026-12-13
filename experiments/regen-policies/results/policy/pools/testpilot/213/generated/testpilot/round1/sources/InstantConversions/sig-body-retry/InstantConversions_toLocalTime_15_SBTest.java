package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.*;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toLocalTime_15_SBTest {

    @Test
    public void testToLocalTime() {
        // Preserve the original default time zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // -----------------------------------------------------------------
            // Create a minimal mock Converter – the implementation of
            // InstantConversions.toLocalTime only needs a non‑null Converter
            // that can return an (empty) options map.
            // -----------------------------------------------------------------
            Converter mockConverter = mock(Converter.class);
            when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

            // 1️⃣ Convert an Instant (epoch seconds) to LocalTime
            Instant instant = Instant.ofEpochSecond(1622548800L); // 2021‑06‑01T12:00:00Z
            LocalTime expectedFromInstant = LocalTime.of(12, 0);
            assertEquals("Instant should be converted to its UTC time component",
                    expectedFromInstant,
                    InstantConversions.toLocalTime(instant, mockConverter));

            // 2️⃣ Convert a java.util.Date representing the same instant
            Date date = Date.from(instant);
            assertEquals("Date should be converted to the same UTC time component",
                    expectedFromInstant,
                    InstantConversions.toLocalTime(date, mockConverter));

            // 3️⃣ Convert a ZonedDateTime with a non‑UTC zone – the method should return the *local* time of that zone
            ZonedDateTime zoned = ZonedDateTime.of(2021, 6, 1, 15, 30, 45, 0, ZoneId.of("America/New_York"));
            LocalTime expectedFromZoned = LocalTime.of(15, 30, 45);
            assertEquals("ZonedDateTime should yield its own local time component",
                    expectedFromZoned,
                    InstantConversions.toLocalTime(zoned, mockConverter));

        } finally {
            // Restore the original default time zone to avoid side effects on other tests
            TimeZone.setDefault(original);
        }
    }
}
