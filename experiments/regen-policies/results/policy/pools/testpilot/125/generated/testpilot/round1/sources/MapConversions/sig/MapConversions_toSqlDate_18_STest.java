package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 */
public class MapConversions_toSqlDate_18_STest {

    @Test
    public void testToSqlDate() {
        // -------------------------------------------------
        // 1. java.util.Date -> java.sql.Date
        // -------------------------------------------------
        // Use a fixed epoch millisecond value to avoid timezone‑related flakiness.
        long fixedMillis = 1630454400000L; // 2021‑09‑01 00:00:00 UTC
        java.util.Date utilDate = new java.util.Date(fixedMillis);
        Converter mockConverter = Mockito.mock(Converter.class);

        Date sqlFromUtilDate = MapConversions.toSqlDate(utilDate, mockConverter);
        assertNotNull("Conversion of java.util.Date should not be null", sqlFromUtilDate);
        assertEquals("java.sql.Date value should match the original milliseconds",
                new Date(fixedMillis), sqlFromUtilDate);

        // -------------------------------------------------
        // 2. java.sql.Timestamp -> java.sql.Date (date part only)
        // -------------------------------------------------
        // Timestamp includes nanoseconds; the conversion should drop the time‑of‑day.
        Timestamp timestamp = new Timestamp(fixedMillis + 12_345L); // add a few ms to prove truncation
        Date sqlFromTimestamp = MapConversions.toSqlDate(timestamp, mockConverter);
        assertNotNull("Conversion of java.sql.Timestamp should not be null", sqlFromTimestamp);
        // java.sql.Date stores the same epoch millis, but its toString() shows only the date.
        assertEquals("java.sql.Date from Timestamp should have the same day",
                new Date(fixedMillis), sqlFromTimestamp);

        // -------------------------------------------------
        // 3. String (ISO‑8601 date) -> java.sql.Date
        // -------------------------------------------------
        String isoDate = "2021-09-01";
        Date sqlFromString = MapConversions.toSqlDate(isoDate, mockConverter);
        assertNotNull("Conversion of ISO‑8601 String should not be null", sqlFromString);
        assertEquals("java.sql.Date from String should equal Date.valueOf",
                Date.valueOf(isoDate), sqlFromString);

        // -------------------------------------------------
        // 4. Null input -> null result
        // -------------------------------------------------
        assertNull("Null input should produce null output",
                MapConversions.toSqlDate(null, mockConverter));
    }
}
