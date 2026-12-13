package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert2float(Object)}.
 */
public class Converter_convert2float_29_STest {

    @Test
    public void testConvert2float() {
        // null should be converted to the default float value (0.0f)
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer → float
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // Double → float (with a small delta for floating‑point rounding)
        assertEquals(3.14f, Converter.convert2float(Double.valueOf(3.14)), 0.00001f);

        // String containing a numeric value → float
        assertEquals(2.5f, Converter.convert2float("2.5"), 0.0f);

        // Non‑numeric String should cause a conversion exception
        try {
            Converter.convert2float("abc");
            fail("Expected an exception when converting a non‑numeric string to float");
        } catch (Exception e) {
            // The implementation may throw NumberFormatException or IllegalArgumentException
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NumberFormatException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }
}
