package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_13_STest {

    @Test
    public void testConvertToTimestamp() {
        // 2021-01-01 00:00:00.000 UTC expressed as epoch milliseconds
        final long epochMillis = 1609459200000L;

        // 1. Null input should return null
        assertNull("Null input must produce null", Converter.convertToTimestamp(null));

        // 2. Input is already a Timestamp – should return the same instance (or an equal one)
        Timestamp originalTs = new Timestamp(epochMillis);
        Timestamp tsFromTs = Converter.convertToTimestamp(originalTs);
        // The contract of Converter is to return the same instance when possible.
        // If the implementation creates a new instance, the equality check will still pass.
        assertTrue("Timestamp from Timestamp should be same or equal",
                tsFromTs == originalTs || originalTs.equals(tsFromTs));

        // 3. java.util.Date conversion
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertEquals("Timestamp from Date must match epoch millis", new Timestamp(epochMillis), tsFromDate);

        // 4. Long (epoch milliseconds) conversion
        Long epochLong = Long.valueOf(epochMillis);
        Timestamp tsFromLong = Converter.convertToTimestamp(epochLong);
        assertEquals("Timestamp from Long must match epoch millis", new Timestamp(epochMillis), tsFromLong);

        // 5. String conversion – the library accepts the standard JDBC timestamp literal format
        String tsString = "2021-01-01 00:00:00.0";
        Timestamp tsFromString = Converter.convertToTimestamp(tsString);
        assertEquals("Timestamp from String must be parsed correctly",
                Timestamp.valueOf(tsString), tsFromString);
    }
}
