package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // 1. Convert a numeric String
        Double fromString = StringConversions.toDouble("123.45", null);
        assertEquals(Double.valueOf(123.45), fromString);

        // 2. Convert a numeric String that represents an integer
        Double fromIntegerString = StringConversions.toDouble("10", null);
        assertEquals(Double.valueOf(10.0), fromIntegerString);

        // 3. Convert a null reference – should return null
        Double fromNull = StringConversions.toDouble(null, null);
        assertNull(fromNull);
    }
}
