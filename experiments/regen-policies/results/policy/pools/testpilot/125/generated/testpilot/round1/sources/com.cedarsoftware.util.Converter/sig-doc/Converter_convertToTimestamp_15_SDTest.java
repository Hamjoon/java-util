package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_15_SDTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. null input should return null
        assertNull("convertToTimestamp(null) must return null", Converter.convertToTimestamp(null));

        // 2. Convert from java.util.Date
        long epochMillis = 1633072800123L; // 2021‑10‑01 07:20:00.123 UTC
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertNotNull("Timestamp from Date should not be null", tsFromDate);
        assertEquals("Timestamp from Date must have same epoch millis", epochMillis, tsFromDate.getTime());

        // 3. Convert from java.sql.Timestamp (should be identity)
        Timestamp originalTs = new Timestamp(epochMillis);
        Timestamp tsFromTimestamp = Converter.convertToTimestamp(originalTs);
        assertNotNull("Timestamp from Timestamp should not be null", tsFromTimestamp);
        assertEquals("Timestamp from Timestamp must be equal to original", originalTs, tsFromTimestamp);
        assertEquals("Timestamp from Timestamp must preserve epoch millis", epochMillis, tsFromTimestamp.getTime());

        // 4. Convert from a Long representing epoch milliseconds
        Long epochLong = Long.valueOf(epochMillis);
        Timestamp tsFromLong = Converter.convertToTimestamp(epochLong);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp from Long must have same epoch millis", epochMillis, tsFromLong.getTime());

        // 5. Convert from a String that can be parsed as a timestamp
        // The exact format accepted by Converter is not documented here, but most implementations accept the
        // standard JDBC timestamp literal "yyyy-MM-dd HH:mm:ss[.fffffffff]". We use that format.
        String tsString = "2021-10-01 07:20:00.123";
        Timestamp tsFromString = Converter.convertToTimestamp(tsString);
        assertNotNull("Timestamp from String should not be null", tsFromString);
        assertEquals("Timestamp from String must have same epoch millis", epochMillis, tsFromString.getTime());
    }
}
