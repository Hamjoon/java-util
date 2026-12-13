package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link Converter#convertToLocalDateTime(Object)}.
 */
public class Converter_convertToLocalDateTime_16_STest {

    @Test
    public void testConvertToLocalDateTime() {
        // The reference LocalDateTime we will compare against
        LocalDateTime expected = LocalDateTime.of(2023, 5, 15, 13, 45, 30);

        // 1. Converting a LocalDateTime should return the same instance (or an equal one)
        LocalDateTime fromLdt = Converter.convertToLocalDateTime(expected);
        assertEquals("Conversion from LocalDateTime failed", expected, fromLdt);

        // 2. Converting a java.util.Date (using the system default zone) should yield the same LocalDateTime
        ZonedDateTime zdt = expected.atZone(ZoneId.systemDefault());
        Date date = Date.from(zdt.toInstant());
        LocalDateTime fromDate = Converter.convertToLocalDateTime(date);
        assertEquals("Conversion from java.util.Date failed", expected, fromDate);

        // 3. Converting a java.sql.Timestamp should also yield the same LocalDateTime
        Timestamp timestamp = Timestamp.from(zdt.toInstant());
        LocalDateTime fromTimestamp = Converter.convertToLocalDateTime(timestamp);
        assertEquals("Conversion from java.sql.Timestamp failed", expected, fromTimestamp);

        // 4. Converting an ISO‑8601 string should produce the same LocalDateTime
        String isoString = expected.toString(); // e.g. "2023-05-15T13:45:30"
        LocalDateTime fromString = Converter.convertToLocalDateTime(isoString);
        assertEquals("Conversion from ISO‑8601 String failed", expected, fromString);

        // 5. Converting null should return null (the contract of the method)
        assertNull("Conversion of null should return null", Converter.convertToLocalDateTime(null));
    }
}
