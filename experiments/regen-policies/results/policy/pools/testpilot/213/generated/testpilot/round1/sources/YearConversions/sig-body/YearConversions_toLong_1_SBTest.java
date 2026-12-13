package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.sql.Date;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 * The method simply forwards to {@code toInt}, so we verify that a variety of
 * supported input types are correctly converted to a {@code long} value.
 */
public class YearConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Integer input
        assertEquals(1999L, YearConversions.toLong(Integer.valueOf(1999), null));

        // Long input (should be cast to long without change)
        assertEquals(2005L, YearConversions.toLong(Long.valueOf(2005L), null));

        // String numeric input
        assertEquals(2020L, YearConversions.toLong("2020", null));

        // java.time.Year input
        assertEquals(2021L, YearConversions.toLong(Year.of(2021), null));

        // java.sql.Date input (the year part of the date)
        assertEquals(2022L, YearConversions.toLong(Date.valueOf("2022-07-15"), null));

        // Null input – the implementation returns 0 for a null source (as per toInt contract)
        assertEquals(0L, YearConversions.toLong(null, null));
    }
}
