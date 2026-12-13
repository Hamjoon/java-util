package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_15_SBDTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. null input should return null
        assertNull("Null input must produce null", Converter.convertToTimestamp(null));

        // 2. Convert from java.sql.Timestamp (identity)
        String tsString = "2021-01-01 00:00:00.123";
        Timestamp expected = Timestamp.valueOf(tsString);
        Timestamp fromTimestamp = Converter.convertToTimestamp(expected);
        assertNotNull("Conversion from Timestamp should not be null", fromTimestamp);
        assertEquals("Timestamp conversion should be identity", expected, fromTimestamp);

        // 3. Convert from java.util.Date
        Date date = new Date(expected.getTime());
        Timestamp fromDate = Converter.convertToTimestamp(date);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("Timestamp from Date must match expected time", expected.getTime(), fromDate.getTime());

        // 4. Convert from Long (epoch milliseconds)
        Long epochMillis = expected.getTime();
        Timestamp fromLong = Converter.convertToTimestamp(epochMillis);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("Timestamp from Long must match expected time", expected.getTime(), fromLong.getTime());

        // 5. Convert from String
        Timestamp fromString = Converter.convertToTimestamp(tsString);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("Timestamp from String must match expected time", expected.getTime(), fromString.getTime());

        // 6. Convert from java.time.LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 123_000_000);
        Timestamp fromLDT = Converter.convertToTimestamp(ldt);
        assertNotNull("Conversion from LocalDateTime should not be null", fromLDT);
        assertEquals("Timestamp from LocalDateTime must match expected time", expected.getTime(), fromLDT.getTime());
    }
}
