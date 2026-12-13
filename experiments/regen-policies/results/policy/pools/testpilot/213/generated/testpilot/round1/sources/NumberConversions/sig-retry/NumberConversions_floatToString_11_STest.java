package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class NumberConversions_floatToString_11_STest {

    @Test
    public void testFloatToString() {
        // Simple float value
        assertEquals("123.45", NumberConversions.floatToString(123.45f, null));

        // Whole number float – the implementation drops the trailing .0
        assertEquals("1", NumberConversions.floatToString(1.0f, null));

        // Zero – the implementation drops the trailing .0
        assertEquals("0", NumberConversions.floatToString(0.0f, null));

        // Special floating‑point values
        assertEquals("NaN", NumberConversions.floatToString(Float.NaN, null));
        assertEquals("Infinity", NumberConversions.floatToString(Float.POSITIVE_INFINITY, null));
        assertEquals("-Infinity", NumberConversions.floatToString(Float.NEGATIVE_INFINITY, null));

        // Double values are also accepted by the method
        assertEquals("123.45", NumberConversions.floatToString(123.45d, null));
        assertEquals("NaN", NumberConversions.floatToString(Double.NaN, null));
        assertEquals("Infinity", NumberConversions.floatToString(Double.POSITIVE_INFINITY, null));
        assertEquals("-Infinity", NumberConversions.floatToString(Double.NEGATIVE_INFINITY, null));

        // Null input should return null (the method is tolerant of nulls)
        assertNull(NumberConversions.floatToString(null, null));
    }
}
