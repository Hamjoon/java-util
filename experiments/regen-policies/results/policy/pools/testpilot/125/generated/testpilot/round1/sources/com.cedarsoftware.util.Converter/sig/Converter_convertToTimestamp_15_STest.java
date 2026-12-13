package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToTimestamp(Object)}.
 */
public class Converter_convertToTimestamp_15_STest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Convert from java.util.Date (epoch 0)
        Date epochDate = new Date(0L);
        Timestamp tsFromDate = Converter.convertToTimestamp(epochDate);
        assertEquals(new Timestamp(0L), tsFromDate);

        // 2. Convert from a String in the standard Timestamp format
        String tsString = "2023-01-01 12:34:56.789";
        Timestamp expectedFromString = Timestamp.valueOf(tsString);
        Timestamp tsFromString = Converter.convertToTimestamp(tsString);
        assertEquals(expectedFromString, tsFromString);

        // 3. Convert from a Long representing milliseconds since epoch
        long millis = 1609459200000L; // 2021-01-01 00:00:00 UTC
        Timestamp expectedFromLong = new Timestamp(millis);
        Timestamp tsFromLong = Converter.convertToTimestamp(millis);
        assertEquals(expectedFromLong, tsFromLong);

        // 4. Convert from null – should return null
        assertNull(Converter.convertToTimestamp(null));
    }
}
