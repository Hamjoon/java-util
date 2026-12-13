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

        // Integer (Number) should first be turned into a Year, then converted
        Integer int1995 = 1995;
        Year year1995 = Year.of(int1995);
        assertEquals(1995L, YearConversions.toLong(year1995, null));

        // String representation of a year should be parsed into a Year, then converted
        String str2000 = "2000";
        Year year2000 = Year.parse(str2000);
        assertEquals(2000L, YearConversions.toLong(year2000, null));

        // Null input should result in a NullPointerException (as per current implementation)
        try {
            YearConversions.toLong(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
