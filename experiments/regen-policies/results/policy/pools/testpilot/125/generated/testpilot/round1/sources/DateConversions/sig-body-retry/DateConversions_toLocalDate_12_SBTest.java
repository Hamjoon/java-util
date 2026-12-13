package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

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
            // -----------------------------------------------------------------
            // Mock a Converter that returns a non‑null ConverterOptions with a
            // deterministic ZoneId (UTC).  DateConversions uses
            // converter.getOptions().getZoneId() internally, so both calls must
            // be stubbed.
            // -----------------------------------------------------------------
            Converter mockConverter = Mockito.mock(Converter.class);
            ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
            Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
            Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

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
