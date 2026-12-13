package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_25_SBTest {

    @Test
    public void testConvertToShort() {
        // Integer to Short conversion
        Short fromInt = Converter.convertToShort(123);
        assertEquals(Short.valueOf((short) 123), fromInt);

        // String to Short conversion
        Short fromString = Converter.convertToShort("456");
        assertEquals(Short.valueOf((short) 456), fromString);

        // Null input should return null
        Short fromNull = Converter.convertToShort(null);
        assertNull(fromNull);
    }
}
