package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // Force a deterministic default time‑zone for the test
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // -----------------------------------------------------------------
            // Create a mock Converter that safely handles all calls made by the
            // method under test.  The implementation of LocalDateTimeConversions
            // expects a non‑null Converter and calls getOptions() on it, so we
            // stub that method to return an empty map.  For the fallback case we
            // also stub convert(...) to return a predefined value.
            // -----------------------------------------------------------------
            Converter mockConverter = Mockito.mock(Converter.class);
            Mockito.when(mockConverter.getOptions()).thenReturn(new HashMap<>());

            // 1. Direct LocalDateTime instance – should be returned unchanged
            LocalDateTime now = LocalDateTime.of(2022, 5, 10, 12, 30, 45);
            assertSame("LocalDateTime instance should be returned as‑is",
                    now,
                    LocalDateTimeConversions.toLocalDateTime(now, mockConverter));

            // 2. java.util.Date – should be converted using the default zone (UTC here)
            Date date = new Date(Instant.parse("2020-01-02T03:04:05Z").toEpochMilli());
            LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
            assertEquals("Date should be converted to the correct LocalDateTime",
                    expectedFromDate,
                    LocalDateTimeConversions.toLocalDateTime(date, mockConverter));

            // 3. ISO‑8601 String – should be parsed to LocalDateTime
            String isoString = "2021-12-31T23:59:59";
            LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
            assertEquals("ISO‑8601 string should be parsed correctly",
                    expectedFromString,
                    LocalDateTimeConversions.toLocalDateTime(isoString, mockConverter));

            // 4. Fallback conversion via a mocked Converter
            Object unknown = new Object();
            LocalDateTime fallbackResult = LocalDateTime.of(1999, 12, 31, 23, 59, 59);
            Mockito.when(mockConverter.convert(unknown, LocalDateTime.class)).thenReturn(fallbackResult);

            LocalDateTime actualFallback = LocalDateTimeConversions.toLocalDateTime(unknown, mockConverter);
            assertEquals("Fallback conversion should return the mock's result",
                    fallbackResult,
                    actualFallback);
            Mockito.verify(mockConverter).convert(unknown, LocalDateTime.class);
        } finally {
            // Restore original time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
