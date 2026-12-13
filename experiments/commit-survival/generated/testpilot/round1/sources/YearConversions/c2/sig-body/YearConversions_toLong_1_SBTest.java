package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Year;

public class YearConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Year instance should be converted to its numeric value
        Year year2021 = Year.of(2021);
        assertEquals(2021L, YearConversions.toLong(year2021, null));

        // Integer (Number) should be converted directly
        Integer int1995 = 1995;
        assertEquals(1995L, YearConversions.toLong(int1995, null));

        // String representation of a year should be parsed
        String str2000 = "2000";
        assertEquals(2000L, YearConversions.toLong(str2000, null));

        // Null input should result in a NullPointerException (as per current implementation)
        try {
            YearConversions.toLong(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
