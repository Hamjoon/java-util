package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class DateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Normal case: a Date instance should be converted to its epoch milliseconds.
        long expectedMillis = 1620000000000L; // arbitrary fixed timestamp
        Date date = new Date(expectedMillis);
        long actualMillis = DateConversions.toLong(date, null);
        assertEquals("The converted long value should match the Date's time", expectedMillis, actualMillis);

        // Edge case: passing a non‑Date object should result in a ClassCastException.
        try {
            DateConversions.toLong("not a date", null);
            fail("Expected ClassCastException when converting a non‑Date object");
        } catch (ClassCastException e) {
            // Expected path – test passes.
        }
    }
}
