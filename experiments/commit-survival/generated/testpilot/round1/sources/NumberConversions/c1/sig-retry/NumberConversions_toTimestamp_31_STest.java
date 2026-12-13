package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 */
public class NumberConversions_toTimestamp_31_STest {

    @Test
    public void testToTimestamp() {
        // 1. Null input should throw NullPointerException (current implementation behavior)
        assertThrows("Null source should throw NullPointerException",
                NullPointerException.class,
                () -> NumberConversions.toTimestamp(null, null));

        // 2. Convert a Long representing epoch milliseconds
        long epochMillis = 1622548800000L; // 2021‑06‑01 00:00:00 UTC
        Timestamp tsFromLong = NumberConversions.toTimestamp(epochMillis, null);
        assertNotNull("Timestamp from Long must not be null", tsFromLong);
        assertEquals("Timestamp time from Long should match epoch millis", epochMillis, tsFromLong.getTime());

        // 3. Convert a java.util.Date (which internally stores epoch millis)
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, null);
        assertNotNull("Timestamp from Date must not be null", tsFromDate);
        assertEquals("Timestamp time from Date should match epoch millis", epochMillis, tsFromDate.getTime());

        // 4. Convert a String that can be parsed as a long value
        String millisString = Long.toString(epochMillis);
        Timestamp tsFromString = NumberConversions.toTimestamp(millisString, null);
        assertNotNull("Timestamp from numeric String must not be null", tsFromString);
        assertEquals("Timestamp time from numeric String should match epoch millis", epochMillis, tsFromString.getTime());
    }
}
