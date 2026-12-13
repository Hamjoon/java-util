package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2double(Object)}.
 *
 * The test covers a variety of input types:
 * <ul>
 *   <li>null – should return 0.0</li>
 *   <li>Numbers – should return the exact double value</li>
 *   <li>Boolean – true → 1.0, false → 0.0</li>
 *   <li>String representations of numbers – should be parsed</li>
 *   <li>Non‑numeric strings – should return 0.0</li>
 *   <li>BigDecimal – should be converted preserving precision</li>
 * </ul>
 */
public class Converter_convert2double_32_STest {

    @Test
    public void testConvert2double() {
        // null → 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Primitive wrapper numbers
        assertEquals(42.0, Converter.convert2double(Integer.valueOf(42)), 0.0);
        assertEquals(1234567890123L, Converter.convert2double(Long.valueOf(1234567890123L)), 0.0);
        assertEquals(3.14, Converter.convert2double(Double.valueOf(3.14)), 0.0);

        // Float conversion – compare against the exact double representation of the float value
        float f = 2.71828f;
        assertEquals((double) f, Converter.convert2double(Float.valueOf(f)), 0.0);

        // Boolean values
        assertEquals(1.0, Converter.convert2double(Boolean.TRUE), 0.0);
        assertEquals(0.0, Converter.convert2double(Boolean.FALSE), 0.0);

        // Numeric strings (including leading/trailing whitespace)
        assertEquals(100.0, Converter.convert2double("100"), 0.0);
        assertEquals(-55.5, Converter.convert2double(" -55.5 "), 0.0);
        assertEquals(0.001, Converter.convert2double("1e-3"), 0.0);

        // Non‑numeric strings should yield 0.0 (the Converter treats them as not convertible)
        assertEquals(0.0, Converter.convert2double("not a number"), 0.0);
        assertEquals(0.0, Converter.convert2double(""), 0.0);
        assertEquals(0.0, Converter.convert2double("   "), 0.0);

        // BigDecimal – should preserve the exact value as double
        BigDecimal bd = new BigDecimal("12345.6789");
        assertEquals(bd.doubleValue(), Converter.convert2double(bd), 0.0);
    }
}
