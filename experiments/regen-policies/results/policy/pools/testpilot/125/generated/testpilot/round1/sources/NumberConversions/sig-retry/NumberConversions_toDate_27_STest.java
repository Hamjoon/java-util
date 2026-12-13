package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_STest {

    @Test
    public void testToDateFromLong() {
        // 1. Convert a Long representing epoch milliseconds to a Date.
        Long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date expected = new Date(epochMillis);
        Date actual = NumberConversions.toDate(epochMillis, null);
        assertEquals("Long milliseconds should be converted to the correct Date", expected, actual);
    }

    @Test
    public void testToDateFromInteger() {
        // 2. Convert an Integer (treated as milliseconds) to a Date.
        Integer zeroMillis = 0;
        Date expected = new Date(0L);
        Date actual = NumberConversions.toDate(zeroMillis, null);
        assertEquals("Integer milliseconds should be converted to the correct Date", expected, actual);
    }
}
