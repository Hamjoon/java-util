package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_30_SBDTest {

    @Test
    public void testConvert2float() {
        // Null input should return the defined zero constant
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Direct numeric types
        assertEquals(42.0f, Converter.convert2float(Integer.valueOf(42)), 0.0f);
        assertEquals(3.14f, Converter.convert2float(Double.valueOf(3.14)), 0.0001f);
        assertEquals(-7.5f, Converter.convert2float(Float.valueOf(-7.5f)), 0.0f);

        // String representation of a number
        assertEquals(5.5f, Converter.convert2float("5.5"), 0.0001f);
        assertEquals(-12.34f, Converter.convert2float("-12.34"), 0.0001f);
    }
}
