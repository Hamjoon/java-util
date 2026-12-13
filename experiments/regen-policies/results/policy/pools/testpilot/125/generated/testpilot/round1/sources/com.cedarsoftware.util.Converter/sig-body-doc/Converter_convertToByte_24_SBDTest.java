package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convertToByte_24_SBDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToByte(null));

        // Integer within byte range
        Byte fromInt = Converter.convertToByte(Integer.valueOf(100));
        assertEquals("Integer 100 should convert to Byte 100", Byte.valueOf((byte) 100), fromInt);

        // Long within byte range (negative value)
        Byte fromLong = Converter.convertToByte(Long.valueOf(-5L));
        assertEquals("Long -5 should convert to Byte -5", Byte.valueOf((byte) -5), fromLong);

        // Double (fractional part should be truncated)
        Byte fromDouble = Converter.convertToByte(Double.valueOf(12.9));
        assertEquals("Double 12.9 should convert to Byte 12 (truncated)", Byte.valueOf((byte) 12), fromDouble);

        // String containing a numeric value
        Byte fromString = Converter.convertToByte("7");
        assertEquals("String \"7\" should convert to Byte 7", Byte.valueOf((byte) 7), fromString);

        // Invalid conversion should throw an IllegalArgumentException (or a subclass)
        try {
            Converter.convertToByte(new Object());
            fail("Converting a non‑convertible object must throw an exception");
        } catch (Exception e) {
            assertThat("Exception type should be IllegalArgumentException or subclass",
                    e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
