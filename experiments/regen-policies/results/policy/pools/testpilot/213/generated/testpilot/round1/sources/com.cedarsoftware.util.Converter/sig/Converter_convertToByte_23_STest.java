package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToByte(Object)}.
 */
public class Converter_convertToByte_23_STest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Byte instance should be returned unchanged (value‑wise)
        Byte original = 10;
        assertEquals(original, Converter.convertToByte(original));

        // Numeric types are converted via Number.byteValue()
        assertEquals(Byte.valueOf((byte) 123), Converter.convertToByte(Integer.valueOf(123)));
        assertEquals(Byte.valueOf((byte) -5), Converter.convertToByte(Long.valueOf(-5L)));
        assertEquals(Byte.valueOf((byte) 127), Converter.convertToByte(Short.valueOf((short) 127)));

        // String containing a valid byte literal is parsed
        assertEquals(Byte.valueOf((byte) 7), Converter.convertToByte("7"));

        // Boolean values are mapped to 1 (true) and 0 (false)
        assertEquals(Byte.valueOf((byte) 1), Converter.convertToByte(Boolean.TRUE));
        assertEquals(Byte.valueOf((byte) 0), Converter.convertToByte(Boolean.FALSE));

        // Character is converted using its Unicode code point
        assertEquals(Byte.valueOf((byte) 65), Converter.convertToByte('A'));

        // Invalid String should cause a conversion exception (NumberFormatException or IllegalArgumentException)
        try {
            Converter.convertToByte("notANumber");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NumberFormatException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }
}
