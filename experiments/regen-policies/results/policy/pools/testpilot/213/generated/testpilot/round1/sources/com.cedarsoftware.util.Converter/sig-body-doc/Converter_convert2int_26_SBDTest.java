package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Converter#convert2int(Object)}.
 */
public class Converter_convert2int_26_SBDTest {

    @Test
    public void testConvert2int() {
        // null should yield 0
        assertEquals(0, Converter.convert2int(null));

        // direct Integer instance
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));

        // numeric String
        assertEquals(123, Converter.convert2int("123"));

        // Double – should be truncated toward zero
        assertEquals(5, Converter.convert2int(5.9));

        // Boolean true – typical conversion is 1
        assertEquals(1, Converter.convert2int(Boolean.TRUE));

        // Boolean false – typical conversion is 0
        assertEquals(0, Converter.convert2int(Boolean.FALSE));
    }
}
