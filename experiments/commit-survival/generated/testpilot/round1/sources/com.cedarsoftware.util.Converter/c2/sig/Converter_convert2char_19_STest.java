package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_STest {

    @Test
    public void testConvert2char() {
        // null should be converted to the library's defined NULL_CHAR (i.e. '\0')
        assertEquals(CommonValues.NULL_CHAR, Converter.convert2char(null));

        // Direct Character instance
        assertEquals('A', Converter.convert2char(Character.valueOf('A')));

        // String of length 1 – the single character is returned
        assertEquals('z', Converter.convert2char("z"));

        // String longer than 1 – the first character is used (the library’s contract)
        assertEquals('h', Converter.convert2char("hello"));

        // Numeric conversion – the numeric value is cast to char
        assertEquals((char) 65, Converter.convert2char(Integer.valueOf(65)));
        assertEquals((char) 0x03A9, Converter.convert2char(Long.valueOf(0x03A9L)));

        // Unsupported type – should throw an IllegalArgumentException
        try {
            Converter.convert2char(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
