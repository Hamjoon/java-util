package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_26_SBTest {

    @Test
    public void testConvert2int() {
        // Null input should yield the default value 0
        assertEquals(0, Converter.convert2int(null));

        // Direct numeric types
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));
        assertEquals(123, Converter.convert2int(Long.valueOf(123L)));
        assertEquals(5, Converter.convert2int(Double.valueOf(5.9))); // truncates toward zero

        // String representation of a number
        assertEquals(-7, Converter.convert2int("-7"));

        // Boolean conversion (true → 1, false → 0)
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Character conversion (Unicode code point)
        assertEquals((int) 'A', Converter.convert2int(Character.valueOf('A')));
    }
}
