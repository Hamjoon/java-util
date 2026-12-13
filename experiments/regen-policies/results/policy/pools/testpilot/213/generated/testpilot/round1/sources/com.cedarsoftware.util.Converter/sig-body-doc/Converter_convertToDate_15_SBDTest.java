package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.sql.Timestamp;
import java.sql.Date as SqlDate;
import java.time.Instant;

/**
 * Tests for {@link Converter#convertToDate(Object)}.
 */
public class Converter_convertToDate_15_SBDTest {

    @Test
    public void testConvertToDate() {
        // 1. null input should return null
        assertNull("Null input must produce null output", Converter.convertToDate(null));

        // 2. Passing a java.util.Date should preserve the instant (may return same instance or a copy)
        Date now = new Date();
        Date fromUtilDate = Converter.convertToDate(now);
        assertNotNull("Conversion of java.util.Date must not be null", fromUtilDate);
        assertEquals("Converted java.util.Date must have same epoch millis", now.getTime(), fromUtilDate.getTime());

        // 3. Passing a java.sql.Timestamp should preserve the instant
        Timestamp ts = new Timestamp(1622548800000L); // 2021‑06‑01T12:00:00Z
        Date fromTimestamp = Converter.convertToDate(ts);
        assertNotNull("Conversion of java.sql.Timestamp must not be null", fromTimestamp);
        assertEquals("Converted Timestamp must have same epoch millis", ts.getTime(), fromTimestamp.getTime());

        // 4. Passing a java.sql.Date should preserve the instant (time set to midnight UTC)
        SqlDate sqlDate = new SqlDate(1622548800000L);
        Date fromSqlDate = Converter.convertToDate(sqlDate);
        assertNotNull("Conversion of java.sql.Date must not be null", fromSqlDate);
        assertEquals("Converted java.sql.Date must have same epoch millis", sqlDate.getTime(), fromSqlDate.getTime());

        // 5. Passing a Long (epoch milliseconds) should be interpreted as a Date
        Long epoch = 1622548800000L;
        Date fromLong = Converter.convertToDate(epoch);
        assertNotNull("Conversion of Long epoch must not be null", fromLong);
        assertEquals("Converted Long must have same epoch millis", epoch.longValue(), fromLong.getTime());

        // 6. Passing an ISO‑8601 string should be parsed correctly
        String iso = "2021-06-01T00:00:00Z";
        Date fromString = Converter.convertToDate(iso);
        assertNotNull("Conversion of ISO‑8601 string must not be null", fromString);
        Instant instant = Instant.parse(iso);
        assertEquals("Converted ISO‑8601 string must match expected epoch millis",
                     instant.toEpochMilli(), fromString.getTime());
    }
}
