package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert2float(Object)}.
 */
public class Converter_convert2float_29_SBTest {

    @Test
    public void testConvert2float() {
        // null should return the defined zero constant
        assertEquals("null input should yield FLOAT_ZERO",
                CommonValues.FLOAT_ZERO,
                Converter.convert2float(null),
                0.0f);

        // Integer conversion
        assertEquals("Integer conversion failed",
                42.0f,
                Converter.convert2float(Integer.valueOf(42)),
                0.0f);

        // Long conversion
        assertEquals("Long conversion failed",
                123456789L,
                (long) Converter.convert2float(Long.valueOf(123456789L)),
                0L);

        // Double conversion (allow a small delta)
        assertThat("Double conversion failed",
                Converter.convert2float(Double.valueOf(3.14159)),
                closeTo(3.14159f, 0.00001f));

        // String conversion (numeric string)
        assertThat("String conversion failed",
                Converter.convert2float("2.71828"),
                closeTo(2.71828f, 0.00001f));

        // Float conversion (already a float)
        assertEquals("Float identity conversion failed",
                5.5f,
                Converter.convert2float(Float.valueOf(5.5f)),
                0.0f);
    }
}
