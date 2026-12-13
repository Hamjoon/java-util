package com.cedarsoftware.util.convert;

import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Year input should be converted to a float representing the year value
        assertEquals(5.0f, YearConversions.toFloat(Year.of(5), null), 0.0f);

        // String numeric input should be parsed as a Year and then converted to float
        assertEquals(2022.0f, YearConversions.toFloat("2022", null), 0.0f);

        // Another Year instance
        assertEquals(3.0f, YearConversions.toFloat(Year.of(3), null), 0.0f);

        // Large year value – verify conversion to float (allow a small delta for precision)
        assertEquals(123456789.0f, YearConversions.toFloat(Year.of(123456789), null), 0.001f);
    }
}
