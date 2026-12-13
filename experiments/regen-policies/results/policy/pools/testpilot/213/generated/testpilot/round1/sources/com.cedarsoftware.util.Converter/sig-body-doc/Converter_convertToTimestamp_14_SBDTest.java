package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToTimestamp(Object)}.
 */
public class Converter_convertToTimestamp_14_SBDTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToTimestamp(null));

        // 2. Converting a java.util.Date should produce a Timestamp with the same epoch millis
        Date now = new Date();
        Timestamp tsFromDate = Converter.convertToTimestamp(now);
        assertNotNull("Conversion from Date should not be null", tsFromDate);
        assertEquals("Timestamp from Date must have same time value", now.getTime(), tsFromDate.getTime());

        // 3. Converting a java.sql.Timestamp should return an equal Timestamp (same instant)
        Timestamp originalTs = new Timestamp(now.getTime() + 123L); // add a few ms to differentiate
        Timestamp tsFromTimestamp = Converter.convertToTimestamp(originalTs);
        assertNotNull("Conversion from Timestamp should not be null", tsFromTimestamp);
        assertEquals("Timestamp converted from Timestamp must be equal", originalTs, tsFromTimestamp);
        // Equality of Timestamp also checks nanoseconds, so we compare the whole object
        assertEquals("Nanoseconds must be preserved", originalTs.getNanos(), tsFromTimestamp.getNanos());

        // 4. Converting a properly formatted String should yield the expected Timestamp
        String timestampString = "2023-01-02 15:30:45.123456789";
        Timestamp expected = Timestamp.valueOf(timestampString);
        Timestamp tsFromString = Converter.convertToTimestamp(timestampString);
        assertNotNull("Conversion from String should not be null", tsFromString);
        assertEquals("Timestamp from String must match expected value", expected, tsFromString);
        assertEquals("Nanoseconds must be preserved for String conversion",
                expected.getNanos(), tsFromString.getNanos());
    }
}
