package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DateConversions#toLocalDate(Object, Converter)}.
 */
public class DateConversions_toLocalDate_12_SBTest {

    @Test
    public void testToLocalDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Mock a Converter – DateConversions does not need it for the tested inputs,
            // but the method signature requires a non‑null instance.
            Converter mockConverter = Mockito.mock(Converter.class);

            // 1️⃣ Convert a java.util.Date (instant 2023‑01‑15T10:30:00Z) → LocalDate 2023‑01‑15
            Instant instant = Instant.parse("2023-01-15T10:30:00Z");
            Date javaUtilDate = Date.from(instant);
            LocalDate fromDate = DateConversions.toLocalDate(javaUtilDate, mockConverter);
            assertEquals(LocalDate.of(2023, 1, 15), fromDate);

            // 2️⃣ Pass a LocalDate directly – the method should return the same instance/value
            LocalDate directLocalDate = LocalDate.of(2022, 12, 31);
            LocalDate fromLocalDate = DateConversions.toLocalDate(directLocalDate, mockConverter);
            assertEquals(directLocalDate, fromLocalDate);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
