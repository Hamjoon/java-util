package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_31_SDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Numeric types
        assertEquals(Float.valueOf(42f), Converter.convertToFloat(Integer.valueOf(42)));
        assertEquals(Float.valueOf(3.14f), Converter.convertToFloat(Double.valueOf(3.14)));
        // Long values are converted to float preserving the integral part only
        assertEquals(Float.valueOf(-7.0f), Converter.convertToFloat(Long.valueOf(-7L)));

        // String representations
        assertEquals(Float.valueOf(7.5f), Converter.convertToFloat("7.5"));
        assertEquals(Float.valueOf(2.0f), Converter.convertToFloat(" 2 "));

        // Boolean values
        assertEquals(Float.valueOf(1.0f), Converter.convertToFloat(Boolean.TRUE));
        assertEquals(Float.valueOf(0.0f), Converter.convertToFloat(Boolean.FALSE));

        // Non‑numeric string should yield null (conversion not possible)
        assertNull(Converter.convertToFloat("not a number"));
    }
}
