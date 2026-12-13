package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

import static org.junit.Assert.*;

public class StringConversions_toTimestamp_26_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter (StringConversions does not use it for the tested paths)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Passing a Timestamp should return the same instance
        Timestamp originalTs = new Timestamp(123456789L);
        Timestamp resultTs = StringConversions.toTimestamp(originalTs, converter);
        assertSame("Timestamp instance should be returned unchanged", originalTs, resultTs);

        // 2. Passing a java.util.Date should be converted to a Timestamp with the same epoch millis
        Date date = new Date(987654321L);
        Timestamp expectedFromDate = new Timestamp(date.getTime());
        Timestamp resultFromDate = StringConversions.toTimestamp(date, converter);
        assertNotNull("Result should not be null for Date input", resultFromDate);
        assertEquals("Timestamp from Date should have same time", expectedFromDate.getTime(), resultFromDate.getTime());

        // 3. Passing a String that matches a known date‑time pattern
        // The format "yyyy-MM-dd HH:mm:ss.SSS" is accepted by java.sql.Timestamp.valueOf
        String dateString = "2022-03-04 05:06:07.123";
        Timestamp expectedFromString = Timestamp.valueOf(dateString);
        Timestamp resultFromString = StringConversions.toTimestamp(dateString, converter);
        assertNotNull("Result should not be null for String input", resultFromString);
        assertEquals("Timestamp from String should match expected", expectedFromString, resultFromString);

        // 4. Passing null should return null
        assertNull("Null input should produce null output", StringConversions.toTimestamp(null, converter));
    }
}
