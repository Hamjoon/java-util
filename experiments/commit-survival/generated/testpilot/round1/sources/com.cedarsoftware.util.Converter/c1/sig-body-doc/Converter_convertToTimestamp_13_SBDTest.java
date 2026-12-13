package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_13_SBDTest {

    @Test
    public void testConvertToTimestamp() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToTimestamp(null));

        // Convert from java.util.Date
        Date now = new Date();
        Timestamp expectedFromDate = new Timestamp(now.getTime());
        Timestamp actualFromDate = Converter.convertToTimestamp(now);
        assertEquals("Conversion from java.util.Date failed", expectedFromDate, actualFromDate);

        // Convert from Long (epoch milliseconds)
        long epochMillis = now.getTime();
        Timestamp expectedFromLong = new Timestamp(epochMillis);
        Timestamp actualFromLong = Converter.convertToTimestamp(epochMillis);
        assertEquals("Conversion from Long failed", expectedFromLong, actualFromLong);

        // Convert from String containing a long value
        String epochString = Long.toString(epochMillis);
        Timestamp expectedFromString = new Timestamp(epochMillis);
        Timestamp actualFromString = Converter.convertToTimestamp(epochString);
        assertEquals("Conversion from String failed", expectedFromString, actualFromString);
    }
}
