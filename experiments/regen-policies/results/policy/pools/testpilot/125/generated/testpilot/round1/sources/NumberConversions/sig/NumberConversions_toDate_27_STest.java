package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_STest {

    @Test
    public void testToDate() {
        // 1. Convert a Long representing epoch milliseconds to a Date.
        Long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date expectedFromLong = new Date(epochMillis);
        Date actualFromLong = NumberConversions.toDate(epochMillis, null);
        assertEquals("Long milliseconds should be converted to the correct Date", expectedFromLong, actualFromLong);

        // 2. Convert an Integer (treated as milliseconds) to a Date.
        Integer zeroMillis = 0;
        Date expectedFromInt = new Date(0L);
        Date actualFromInt = NumberConversions.toDate(zeroMillis, null);
        assertEquals("Integer milliseconds should be converted to the correct Date", expectedFromInt, actualFromInt);

        // 3. Pass an existing Date – the method should return the same instance.
        Date now = new Date();
        Date actualFromDate = NumberConversions.toDate(now, null);
        assertSame("If the source object is already a Date, the same instance should be returned", now, actualFromDate);
    }
}
