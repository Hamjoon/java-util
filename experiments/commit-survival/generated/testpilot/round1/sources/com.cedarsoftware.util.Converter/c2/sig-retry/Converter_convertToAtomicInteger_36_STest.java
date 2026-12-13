package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_convertToAtomicInteger_36_STest {

    @Test
    public void testConvertToAtomicInteger() {
        // null input should return null
        assertNull(Converter.convertToAtomicInteger(null));

        // AtomicInteger input should be converted to an AtomicInteger with the same value
        AtomicInteger original = new AtomicInteger(5);
        AtomicInteger result = Converter.convertToAtomicInteger(original);
        assertNotNull(result);
        assertEquals(original.get(), result.get());

        // Number inputs should be converted using intValue()
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(10));
        assertEquals(10, fromInt.get());

        AtomicInteger fromLong = Converter.convertToAtomicInteger(Long.valueOf(20L));
        assertEquals(20, fromLong.get());

        // String containing a parsable integer should be converted
        AtomicInteger fromString = Converter.convertToAtomicInteger("30");
        assertEquals(30, fromString.get());

        // Boolean true -> 1, false -> 0
        assertEquals(1, Converter.convertToAtomicInteger(Boolean.TRUE).get());
        assertEquals(0, Converter.convertToAtomicInteger(Boolean.FALSE).get());

        // Unsupported type should throw IllegalArgumentException
        try {
            Converter.convertToAtomicInteger(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
