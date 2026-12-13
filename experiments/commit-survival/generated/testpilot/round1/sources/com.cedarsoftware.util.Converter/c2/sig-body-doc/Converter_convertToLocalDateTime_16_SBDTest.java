package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_16_SBDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToLocalDateTime(null));

        // 2. Passing a LocalDateTime should return the same instance (or an equal one)
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        LocalDateTime resultFromLdt = Converter.convertToLocalDateTime(now);
        assertNotNull("conversion of LocalDateTime must not be null", resultFromLdt);
        assertEquals("conversion of LocalDateTime must be equal to original", now, resultFromLdt);

        // 3. Passing a java.util.Date should be converted to the equivalent LocalDateTime
        Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime resultFromDate = Converter.convertToLocalDateTime(date);
        assertNotNull("conversion of Date must not be null", resultFromDate);
        assertEquals("conversion of Date must match the original LocalDateTime (millis precision)",
                now, resultFromDate);

        // 4. Passing an ISO‑8601 string should be parsed into a LocalDateTime
        String isoString = "2023-01-02T03:04:05";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        LocalDateTime resultFromString = Converter.convertToLocalDateTime(isoString);
        assertNotNull("conversion of String must not be null", resultFromString);
        assertEquals("conversion of ISO‑8601 String must produce the expected LocalDateTime",
                expectedFromString, resultFromString);
    }
}
