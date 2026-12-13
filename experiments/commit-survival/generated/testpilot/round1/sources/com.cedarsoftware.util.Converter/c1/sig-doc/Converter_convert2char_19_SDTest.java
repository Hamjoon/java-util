package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_SDTest {

    @Test
    public void testConvert2char() {
        // null should be converted to the null character
        assertEquals('\0', Converter.convert2char(null));

        // Character instance should be returned unchanged
        assertEquals('A', Converter.convert2char(Character.valueOf('A')));

        // Numeric values should be cast to char (based on their int value)
        assertEquals((char) 65, Converter.convert2char(Integer.valueOf(65)));
        assertEquals((char) 66, Converter.convert2char(Long.valueOf(66L)));
        assertEquals((char) 67, Converter.convert2char(Short.valueOf((short) 67)));

        // Single‑character strings should be converted to the corresponding char
        assertEquals('z', Converter.convert2char("z"));
        assertEquals('5', Converter.convert2char("5"));
    }
}
