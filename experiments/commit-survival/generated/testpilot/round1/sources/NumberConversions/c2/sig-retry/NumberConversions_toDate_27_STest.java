package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.sql.Timestamp;

public class NumberConversions_toDate_27_STest {

    @Test
    public void testToDate() {
        // 1. Convert a Long representing epoch milliseconds to Date
        Long epochMillis = 1622548800000L; // 2021-06-01T12:00:00Z
        Date expectedFromLong = new Date(epochMillis);
        Date resultFromLong = NumberConversions.toDate(epochMillis, null);
        assertNotNull("Result should not be null for Long input", resultFromLong);
        assertEquals("Date converted from Long should match expected", expectedFromLong, resultFromLong);

        // 2. Convert a java.sql.Timestamp to Date
        // Timestamp is a subclass of java.util.Date but NumberConversions.toDate expects a Number,
        // so we pass the underlying epoch milliseconds instead of the Timestamp instance itself.
        Timestamp timestamp = new Timestamp(epochMillis);
        Date resultFromTimestamp = NumberConversions.toDate(timestamp.getTime(), null);
        assertNotNull("Result should not be null for Timestamp input (via epoch millis)", resultFromTimestamp);
        assertEquals("Date converted from Timestamp should match expected", expectedFromLong, resultFromTimestamp);

        // 3. Pass an existing java.util.Date – should return an equal Date
        Date now = new Date();
        Date resultFromDate = NumberConversions.toDate(now, null);
        assertNotNull("Result should not be null for Date input", resultFromDate);
        assertEquals("Date converted from Date should be equal to original", now, resultFromDate);
    }
}
