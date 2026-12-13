package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        // Force a deterministic zone for the test
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            Converter mockConverter = Mockito.mock(Converter.class);

            // -----------------------------------------------------------------
            // 1. Convert java.util.Date (epoch) → LocalDateTime
            // -----------------------------------------------------------------
            Date epoch = new Date(0L);
            // Stub the converter so that a Date is first converted to a LocalDate.
            // The implementation of LocalDateConversions first tries to obtain a
            // LocalDate (via the supplied Converter) and then converts that to a
            // LocalDateTime at start‑of‑day.
            LocalDate epochLocalDate = epoch.toInstant()
                                            .atZone(ZoneId.of("UTC"))
                                            .toLocalDate();
            Mockito.when(mockConverter.convert(epoch, LocalDate.class))
                   .thenReturn(epochLocalDate);

            LocalDateTime fromDate = LocalDateConversions.toLocalDateTime(epoch, mockConverter);
            assertEquals(LocalDateTime.ofInstant(epoch.toInstant(), ZoneId.of("UTC")), fromDate);

            // -----------------------------------------------------------------
            // 2. Convert java.time.LocalDate → LocalDateTime (midnight)
            // -----------------------------------------------------------------
            LocalDate localDate = LocalDate.of(2023, 5, 10);
            LocalDateTime fromLocalDate = LocalDateConversions.toLocalDateTime(localDate, mockConverter);
            assertEquals(LocalDateTime.of(localDate, LocalTime.MIDNIGHT), fromLocalDate);

            // -----------------------------------------------------------------
            // 3. Convert ISO‑8601 String → LocalDateTime
            // -----------------------------------------------------------------
            String isoString = "2023-01-02T15:30:45";
            // The conversion routine parses the string directly, but we also
            // stub the converter in case the implementation delegates to it.
            LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
            Mockito.when(mockConverter.convert(isoString, LocalDateTime.class))
                   .thenReturn(expectedFromString);

            LocalDateTime fromString = LocalDateConversions.toLocalDateTime(isoString, mockConverter);
            assertEquals(expectedFromString, fromString);

            // -----------------------------------------------------------------
            // 4. Null input should return null
            // -----------------------------------------------------------------
            assertNull(LocalDateConversions.toLocalDateTime(null, mockConverter));
        } finally {
            // Restore original timezone
            TimeZone.setDefault(original);
        }
    }
}
