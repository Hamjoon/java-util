package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_29_SDTest {

    @Test
    public void testConvert2float() {
        // null should yield 0.0f
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // Long conversion – compare as float (the method returns a float)
        assertEquals(123456789f, Converter.convert2float(Long.valueOf(123456789L)), 0.0f);

        // Double conversion (fractional part preserved)
        assertEquals(5.5f, Converter.convert2float(Double.valueOf(5.5)), 0.0f);

        // String numeric conversion (positive, negative and decimal)
        assertEquals(-3.2f, Converter.convert2float("-3.2"), 0.0f);
        assertEquals(0.0f, Converter.convert2float("0"), 0.0f);
        assertEquals(42.0f, Converter.convert2float("42"), 0.0f);

        // Boolean conversion (true → 1.0f, false → 0.0f)
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.0f);
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.0f);

        // Invalid string should result in IllegalArgumentException (as per current implementation)
        try {
            Converter.convert2float("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // expected
        } catch (Exception e) {
            fail("Expected IllegalArgumentException but got: " + e);
        }
    }
}
