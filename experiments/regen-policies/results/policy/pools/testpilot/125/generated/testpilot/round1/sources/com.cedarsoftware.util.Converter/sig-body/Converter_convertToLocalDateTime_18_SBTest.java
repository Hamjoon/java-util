package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_18_SBTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Passing a LocalDateTime should return the same instance
        LocalDateTime now = LocalDateTime.now();
        assertSame("Converter should return the same LocalDateTime instance when given one",
                now, Converter.convertToLocalDateTime(now));

        // 2. Passing an ISO‑8601 string should be parsed correctly
        String isoString = "2023-05-10T12:34:56";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 5, 10, 12, 34, 56);
        assertEquals("String should be converted to the expected LocalDateTime",
                expectedFromString, Converter.convertToLocalDateTime(isoString));

        // 3. Passing a java.util.Date should be converted using the system default zone
        Date date = Date.from(expectedFromString.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime expectedFromDate = expectedFromString;
        assertEquals("Date should be converted to the expected LocalDateTime",
                expectedFromDate, Converter.convertToLocalDateTime(date));

        // 4. Passing null should return null
        assertNull("Null input should result in null output",
                Converter.convertToLocalDateTime(null));
    }
}
