package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_convert2AtomicInteger_35_STest {

    @Test
    public void testConvert2AtomicInteger() {
        // null input should return null
        assertNull(Converter.convert2AtomicInteger(null));

        // already an AtomicInteger should be returned unchanged
        AtomicInteger original = new AtomicInteger(5);
        assertSame(original, Converter.convert2AtomicInteger(original));

        // Number (Integer) conversion
        AtomicInteger fromInt = Converter.convert2AtomicInteger(Integer.valueOf(10));
        assertNotNull(fromInt);
        assertEquals(10, fromInt.get());

        // String numeric conversion
        AtomicInteger fromString = Converter.convert2AtomicInteger("20");
        assertNotNull(fromString);
        assertEquals(20, fromString.get());

        // Boolean true conversion -> 1
        AtomicInteger fromTrue = Converter.convert2AtomicInteger(Boolean.TRUE);
        assertNotNull(fromTrue);
        assertEquals(1, fromTrue.get());

        // Boolean false conversion -> 0
        AtomicInteger fromFalse = Converter.convert2AtomicInteger(Boolean.FALSE);
        assertNotNull(fromFalse);
        assertEquals(0, fromFalse.get());

        // Invalid type should throw IllegalArgumentException
        try {
            Converter.convert2AtomicInteger(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
