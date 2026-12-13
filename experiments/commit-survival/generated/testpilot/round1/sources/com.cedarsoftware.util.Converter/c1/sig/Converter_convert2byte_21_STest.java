// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.Converter
// public static byte convert2byte(Object fromInstance)
public class Converter_convert2byte_21_STest {

    @Test
    public void testConvert2byte() {
        // null input should yield the default byte value 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct Byte instance
        assertEquals((byte) 5, Converter.convert2byte(Byte.valueOf((byte) 5)));

        // Number subclasses are converted via byteValue()
        assertEquals((byte) 123, Converter.convert2byte(Integer.valueOf(123)));
        assertEquals((byte) 12, Converter.convert2byte(Double.valueOf(12.9)));

        // Boolean conversion: true -> 1, false -> 0
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // Character conversion uses the Unicode code point
        assertEquals((byte) 65, Converter.convert2byte(Character.valueOf('A')));

        // String containing a valid byte literal
        assertEquals((byte) 7, Converter.convert2byte("7"));

        // Empty string is treated as zero
        assertEquals((byte) 0, Converter.convert2byte(""));

        // Invalid numeric string should result in NumberFormatException
        try {
            Converter.convert2byte("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
