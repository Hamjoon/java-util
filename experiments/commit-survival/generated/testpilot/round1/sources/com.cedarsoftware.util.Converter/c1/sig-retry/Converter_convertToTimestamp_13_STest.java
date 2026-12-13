package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;

public class Converter_convertToTimestamp_13_STest {

    @Test
    public void testConvertToTimestamp() {
        // null input should return null
        assertNull(Converter.convertToTimestamp(null));

        // Input is already a Timestamp – should return an equal Timestamp (not necessarily the same instance)
        Timestamp originalTs = new Timestamp(123456789L);
        Timestamp resultTs = Converter.convertToTimestamp(originalTs);
        assertNotNull("Result must not be null", resultTs);
        assertEquals("Should return a Timestamp equal to the original", originalTs, resultTs);

        // Input is a java.util.Date – should produce a Timestamp with the same epoch millis
        Date date = new Date(987654321L);
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertNotNull("Timestamp from Date must not be null", tsFromDate);
        assertEquals("Timestamp from Date must have same time as Date",
                date.getTime(), tsFromDate.getTime());

        // Input is a Long (epoch milliseconds) – should be converted to a Timestamp
        Long epochMillis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Timestamp tsFromLong = Converter.convertToTimestamp(epochMillis);
        assertNotNull("Timestamp from Long must not be null", tsFromLong);
        assertEquals("Timestamp from Long must have the same epoch millis",
                epochMillis.longValue(), tsFromLong.getTime());

        // Input is a String in the format accepted by Timestamp.valueOf
        String tsString = "2022-12-31 23:59:59.999";
        Timestamp expected = Timestamp.valueOf(tsString);
        Timestamp tsFromString = Converter.convertToTimestamp(tsString);
        assertNotNull("Timestamp from String must not be null", tsFromString);
        assertEquals("Timestamp parsed from String must match expected value",
                expected, tsFromString);
    }
}
