package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Integer input should be converted to the same numeric value as a float
        assertEquals(5.0f, YearConversions.toFloat(Integer.valueOf(5), null), 0.0f);

        // String numeric input should be parsed and returned as a float
        assertEquals(7.0f, YearConversions.toFloat("7", null), 0.0f);

        // Float input should be returned unchanged (as a float)
        assertEquals(3.14f, YearConversions.toFloat(3.14f, null), 0.0f);

        // Long input should be converted to a float preserving the numeric value
        assertEquals(123456789L, (long) YearConversions.toFloat(Long.valueOf(123456789L), null), 0L);
    }
}
