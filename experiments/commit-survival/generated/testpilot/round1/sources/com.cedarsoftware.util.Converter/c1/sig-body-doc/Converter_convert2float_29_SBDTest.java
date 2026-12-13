package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convert2float_29_SBDTest {

    @Test
    public void testConvert2float() {
        // Null input should return the defined zero constant
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(42.0f, Converter.convert2float(Integer.valueOf(42)), 0.0f);

        // Double conversion (allow a small delta for floating‑point rounding)
        assertEquals(2.718f, Converter.convert2float(Double.valueOf(2.718)), 0.001f);

        // String conversion (numeric string)
        assertEquals(-7.5f, Converter.convert2float("-7.5"), 0.001f);

        // Non‑convertible object should result in an IllegalArgumentException
        try {
            Converter.convert2float(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
