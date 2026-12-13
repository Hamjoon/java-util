package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;

public class Converter_convertToTimestamp_13_SBTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Convert from java.util.Date
        Date now = new Date();
        Timestamp tsFromDate = Converter.convertToTimestamp(now);
        assertNotNull("Conversion from Date should not be null", tsFromDate);
        assertEquals("Timestamp value should match Date value", now.getTime(), tsFromDate.getTime());

        // 2. Convert from Long (milliseconds since epoch)
        long millis = System.currentTimeMillis();
        Timestamp tsFromLong = Converter.convertToTimestamp(millis);
        assertNotNull("Conversion from Long should not be null", tsFromLong);
        assertEquals("Timestamp value should match Long value", millis, tsFromLong.getTime());

        // 3. Convert from String in the format accepted by java.sql.Timestamp.valueOf
        String timestampString = "2023-01-02 03:04:05.123";
        Timestamp expected = Timestamp.valueOf(timestampString);
        Timestamp tsFromString = Converter.convertToTimestamp(timestampString);
        assertNotNull("Conversion from String should not be null", tsFromString);
        assertEquals("Timestamp parsed from String should match expected value", expected, tsFromString);

        // 4. Convert from null should return null
        assertNull("Conversion from null should return null", Converter.convertToTimestamp(null));
    }
}
