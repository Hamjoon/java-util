package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_SDTest {

    @Test
    public void testConvert2charValid() {
        // null should be converted to the null character
        assertEquals('\0', Converter.convert2char(null));

        // Direct Character instance (autoboxed from primitive char)
        assertEquals('A', Converter.convert2char('A'));

        // Number (Integer) – value is cast to char
        assertEquals('B', Converter.convert2char(Integer.valueOf('B'))); // 66 -> 'B'

        // Number (Long) – also cast to char
        assertEquals('C', Converter.convert2char(Long.valueOf(67L))); // 67 -> 'C'

        // String of length 1 – first (and only) character is used
        assertEquals('D', Converter.convert2char("D"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvert2charInvalidString() {
        // Strings longer than 1 character are not allowed and should throw an exception
        Converter.convert2char("Hello");
    }
}
