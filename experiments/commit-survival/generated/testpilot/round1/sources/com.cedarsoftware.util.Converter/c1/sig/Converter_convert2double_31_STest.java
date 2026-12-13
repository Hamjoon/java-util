package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2double(Object)}.
 */
public class Converter_convert2double_31_STest {

    @Test
    public void testConvert2double() {
        // null should be converted to the default double value (0.0)
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Primitive wrapper numbers
        assertEquals(5.0, Converter.convert2double(Integer.valueOf(5)), 0.0);
        assertEquals(-3.5, Converter.convert2double(Double.valueOf(-3.5)), 0.0);
        assertEquals(1234567890123L, Converter.convert2double(Long.valueOf(1234567890123L)), 0.0);
        assertEquals(2.71828, Converter.convert2double(Float.valueOf(2.71828f)), 0.000001);

        // BigDecimal should be handled correctly
        assertEquals(9.99, Converter.convert2double(new BigDecimal("9.99")), 0.000001);

        // Numeric strings
        assertEquals(42.0, Converter.convert2double("42"), 0.0);
        assertEquals(-0.001, Converter.convert2double("-0.001"), 0.000001);
        assertEquals(3.14159, Converter.convert2double("3.14159"), 0.000001);

        // Boolean values – true maps to 1.0, false to 0.0
        assertEquals(1.0, Converter.convert2double(Boolean.TRUE), 0.0);
        assertEquals(0.0, Converter.convert2double(Boolean.FALSE), 0.0);

        // Non‑numeric string – should fall back to the default double value (0.0)
        assertEquals(0.0, Converter.convert2double("not a number"), 0.0);

        // Object with a numeric toString()
        Object numericToString = new Object() {
            @Override public String toString() { return "7.77"; }
        };
        assertEquals(7.77, Converter.convert2double(numericToString), 0.000001);
    }
}
