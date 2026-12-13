package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // A known instant (2021‑06‑01T00:00:00Z) – epoch milli = 1622505600000L
            long expectedEpochMilli = Instant.parse("2021-06-01T00:00:00Z").toEpochMilli();

            // Mock Converter – stub getOptions() so that conversion logic can obtain a ZoneId
            Converter mockConverter = Mockito.mock(Converter.class);
            ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
            Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
            Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

            // 1. LocalDate → start of day at UTC
            LocalDate localDate = LocalDate.of(2021, 6, 1);
            long fromLocalDate = LocalDateConversions.toLong(localDate, mockConverter);
            assertEquals("LocalDate conversion failed", expectedEpochMilli, fromLocalDate);

            // 2. LocalDateTime → same instant at UTC
            LocalDateTime localDateTime = LocalDateTime.of(2021, 6, 1, 0, 0);
            long fromLocalDateTime = LocalDateConversions.toLong(localDateTime, mockConverter);
            assertEquals("LocalDateTime conversion failed", expectedEpochMilli, fromLocalDateTime);

            // 3. ZonedDateTime (explicit UTC) → same instant
            ZonedDateTime zonedDateTime = ZonedDateTime.of(localDateTime, ZoneOffset.UTC);
            long fromZonedDateTime = LocalDateConversions.toLong(zonedDateTime, mockConverter);
            assertEquals("ZonedDateTime conversion failed", expectedEpochMilli, fromZonedDateTime);

            // 4. java.util.Date → direct epoch milli
            Date date = new Date(expectedEpochMilli);
            long fromDate = LocalDateConversions.toLong(date, mockConverter);
            assertEquals("Date conversion failed", expectedEpochMilli, fromDate);

            // 5. java.time.Instant → direct epoch milli
            Instant instant = Instant.ofEpochMilli(expectedEpochMilli);
            long fromInstant = LocalDateConversions.toLong(instant, mockConverter);
            assertEquals("Instant conversion failed", expectedEpochMilli, fromInstant);
        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
