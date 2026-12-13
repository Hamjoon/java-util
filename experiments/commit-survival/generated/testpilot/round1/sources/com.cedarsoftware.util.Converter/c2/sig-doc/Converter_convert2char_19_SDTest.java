package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_SDTest {

    @Test
    public void testConvert2char() {
        // null should be converted to the null character
        assertEquals('\0', Converter.convert2char(null));

        // Direct Character instance
        assertEquals('A', Converter.convert2char('A'));

        // Number (Integer) – value is cast to char
        assertEquals('B', Converter.convert2char(Integer.valueOf('B'))); // 66 -> 'B'

        // Number (Long) – also cast to char
        assertEquals('C', Converter.convert2char(Long.valueOf(67L))); // 67 -> 'C'

        // String of length 1 – first (and only) character is used
        assertEquals('D', Converter.convert2char("D"));

        // String longer than 1 – the first character is taken
        assertEquals('H', Converter.convert2char("Hello"));
    }
}
