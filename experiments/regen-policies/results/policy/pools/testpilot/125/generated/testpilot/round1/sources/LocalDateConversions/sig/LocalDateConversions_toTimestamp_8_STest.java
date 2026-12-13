package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateConversions_toTimestamp_8_STest {

    @Test
    public void testToTimestamp() {
        // Mock Converter – the method under test should not need to delegate to it for the supported types.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a LocalDateTime – should produce an identical Timestamp.
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 12, 34, 56, 123_000_000);
        Timestamp expectedFromLdt = Timestamp.valueOf(ldt);
        Timestamp actualFromLdt = LocalDateConversions.toTimestamp(ldt, mockConverter);
        assertEquals("Timestamp from LocalDateTime does not match", expectedFromLdt, actualFromLdt);

        // 2. Convert a LocalDate – should become a Timestamp at midnight of that day.
        LocalDate ld = LocalDate.of(2023, 5, 15);
        Timestamp expectedFromLd = Timestamp.valueOf(LocalDateTime.of(2023, 5, 15, 0, 0));
        Timestamp actualFromLd = LocalDateConversions.toTimestamp(ld, mockConverter);
        assertEquals("Timestamp from LocalDate does not match", expectedFromLd, actualFromLd);

        // 3. Convert a java.util.Date – should preserve the epoch milliseconds.
        Instant instant = Instant.parse("2023-05-15T12:34:56.123Z");
        Date date = Date.from(instant);
        Timestamp expectedFromDate = new Timestamp(date.getTime());
        Timestamp actualFromDate = LocalDateConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp from java.util.Date does not match", expectedFromDate, actualFromDate);

        // 4. Null input should yield null.
        assertNull("Null input should return null", LocalDateConversions.toTimestamp(null, mockConverter));

        // 5. Unsupported type should result in IllegalArgumentException.
        try {
            LocalDateConversions.toTimestamp(Integer.valueOf(5), mockConverter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException ignored) {
            // Expected path.
        }

        // Verify that the mock Converter was never invoked for the supported conversions.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
