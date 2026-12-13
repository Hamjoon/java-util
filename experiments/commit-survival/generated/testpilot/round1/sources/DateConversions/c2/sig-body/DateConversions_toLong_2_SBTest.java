package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class DateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Happy path: a proper java.util.Date instance
        long expected = 1_600_000_000_000L; // an arbitrary timestamp
        Date date = new Date(expected);
        long actual = DateConversions.toLong(date, null);
        assertEquals("The converted long value should match the Date's time", expected, actual);

        // Negative path: passing an object that is not a Date should throw ClassCastException
        Object notADate = "2021-01-01";
        try {
            DateConversions.toLong(notADate, null);
            fail("Expected ClassCastException when converting a non‑Date object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertTrue(e.getMessage().contains("java.util.Date"));
        }
    }
}
