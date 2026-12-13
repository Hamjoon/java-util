package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_13_SDTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToTimestamp(null));

        // 2. java.util.Date conversion
        Date date = new Date(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertNotNull("Timestamp from Date must not be null", tsFromDate);
        assertEquals("Timestamp from Date must have same epoch millis", date.getTime(), tsFromDate.getTime());

        // 3. Long (epoch milliseconds) conversion
        Long epochMillis = 1_650_000_000_123L; // 2022‑04‑14T02:40:00.123Z
        Timestamp tsFromLong = Converter.convertToTimestamp(epochMillis);
        assertNotNull("Timestamp from Long must not be null", tsFromLong);
        assertEquals("Timestamp from Long must have same epoch millis", epochMillis.longValue(), tsFromLong.getTime());

        // 4. String conversion (ISO‑8601 format)
        String isoString = "2023-01-02T03:04:05.123Z";
        Timestamp tsFromString = Converter.convertToTimestamp(isoString);
        assertNotNull("Timestamp from String must not be null", tsFromString);
        // Build the expected timestamp using java.time for exact comparison
        long expectedMillis = LocalDateTime.of(2023, 1, 2, 3, 4, 5, 123_000_000)
                .atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals("Timestamp from String must match expected epoch millis", expectedMillis, tsFromString.getTime());

        // 5. java.time.LocalDateTime conversion
        LocalDateTime ldt = LocalDateTime.of(2024, 5, 6, 7, 8, 9, 456_000_000);
        Timestamp tsFromLdt = Converter.convertToTimestamp(ldt);
        assertNotNull("Timestamp from LocalDateTime must not be null", tsFromLdt);
        long expectedLdtMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals("Timestamp from LocalDateTime must match expected epoch millis", expectedLdtMillis, tsFromLdt.getTime());
    }
}
