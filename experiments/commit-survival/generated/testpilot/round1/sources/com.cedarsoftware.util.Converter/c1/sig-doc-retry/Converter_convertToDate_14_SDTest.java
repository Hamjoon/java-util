package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Date;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.Assert.*;

public class Converter_convertToDate_14_SDTest {

    @Test
    public void testConvertToDate() {
        // 1. Null input should return null
        assertNull("convertToDate(null) must return null", Converter.convertToDate(null));

        // 2. Passing a java.util.Date should return an equal date (same epoch millis)
        Date now = new Date();
        Date result = Converter.convertToDate(now);
        assertNotNull("convertToDate(Date) must not return null", result);
        assertEquals("convertToDate(Date) should have same epoch millis", now.getTime(), result.getTime());

        // 3. Passing a java.sql.Timestamp should be converted to a Date with the same epoch millis
        Timestamp ts = new Timestamp(1620000000123L);
        Date fromTimestamp = Converter.convertToDate(ts);
        assertNotNull("convertToDate(Timestamp) must not return null", fromTimestamp);
        assertEquals("Timestamp and resulting Date must have identical time", ts.getTime(), fromTimestamp.getTime());

        // 4. Passing an ISO‑8601 string should be parsed correctly
        String iso = "2022-03-04T10:20:30Z";
        Date fromString = Converter.convertToDate(iso);
        assertNotNull("convertToDate(String) must not return null", fromString);
        long expectedMillis = Instant.parse(iso).toEpochMilli();
        assertEquals("ISO‑8601 string should be parsed to the correct epoch millis", expectedMillis, fromString.getTime());
    }
}
