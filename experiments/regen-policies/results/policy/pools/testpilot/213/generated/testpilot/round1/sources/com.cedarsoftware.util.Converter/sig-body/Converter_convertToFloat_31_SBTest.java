package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_31_SBTest {

    @Test
    public void testConvertToFloat() {
        // null should return null
        assertNull(Converter.convertToFloat(null));

        // Integer conversion
        Float intResult = Converter.convertToFloat(Integer.valueOf(42));
        assertNotNull(intResult);
        assertEquals(Float.valueOf(42.0f), intResult);

        // Long conversion (may lose precision, but value should be close)
        Float longResult = Converter.convertToFloat(Long.valueOf(123456789L));
        assertNotNull(longResult);
        assertEquals(Float.valueOf(123456789L), longResult);

        // Double conversion
        Float doubleResult = Converter.convertToFloat(Double.valueOf(3.14159));
        assertNotNull(doubleResult);
        assertEquals(Float.valueOf(3.14159f), doubleResult);

        // Float conversion (identity)
        Float originalFloat = Float.valueOf(7.77f);
        Float floatResult = Converter.convertToFloat(originalFloat);
        assertNotNull(floatResult);
        assertSame(originalFloat, floatResult);

        // String conversion
        Float stringResult = Converter.convertToFloat("2.71828");
        assertNotNull(stringResult);
        assertEquals(Float.valueOf(2.71828f), stringResult);
    }
}
