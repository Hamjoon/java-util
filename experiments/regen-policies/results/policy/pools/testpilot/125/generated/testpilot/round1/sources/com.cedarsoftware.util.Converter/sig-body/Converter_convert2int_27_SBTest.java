package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2int(Object)}.
 */
public class Converter_convert2int_27_SBTest {

    @Test
    public void testConvert2int() {
        // null should yield the default value 0
        assertEquals(0, Converter.convert2int(null));

        // Direct numeric types
        assertEquals(42, Converter.convert2int(42));               // Integer
        assertEquals(42, Converter.convert2int(42L));              // Long
        assertEquals(42, Converter.convert2int(42.0));             // Double (exact)
        assertEquals(42, Converter.convert2int(42.9));             // Double (truncates)

        // String containing a number
        assertEquals(123, Converter.convert2int("123"));

        // Boolean values (true → 1, false → 0)
        assertEquals(1, Converter.convert2int(true));
        assertEquals(0, Converter.convert2int(false));

        // BigDecimal should be converted by truncating the fractional part
        assertEquals(123, Converter.convert2int(new BigDecimal("123.45")));

        // Invalid conversion should result in an exception – the exact type is
        // implementation‑specific, so we accept any of the common ones.
        try {
            Converter.convert2int("not a number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertThat(e.getClass().getSimpleName(),
                    Matchers.isOneOf("ConvertException", "NumberFormatException", "IllegalArgumentException"));
        }
    }
}
