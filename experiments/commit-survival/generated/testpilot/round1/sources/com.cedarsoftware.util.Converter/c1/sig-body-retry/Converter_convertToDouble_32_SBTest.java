package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_32_SBTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull(Converter.convertToDouble(null));

        // Integer should be converted to Double with same numeric value
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble(Integer.valueOf(5)));

        // Double should be returned unchanged (as a Double)
        assertEquals(Double.valueOf(3.14), Converter.convertToDouble(Double.valueOf(3.14)));

        // String containing a valid floating‑point number should be parsed
        assertEquals(Double.valueOf(2.718), Converter.convertToDouble("2.718"));

        // String that cannot be parsed as a number should result in IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDouble("not a number"));
    }
}
