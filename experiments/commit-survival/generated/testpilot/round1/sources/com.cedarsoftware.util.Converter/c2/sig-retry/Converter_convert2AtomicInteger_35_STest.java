package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_convert2AtomicInteger_35_STest {

    @Test
    public void testConvert2AtomicInteger() {
        // null input should return an AtomicInteger with value 0 (as per current implementation)
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Converter should not return null for a null input", fromNull);
        assertEquals("AtomicInteger created from null should have value 0", 0, fromNull.get());

        // already an AtomicInteger should be returned unchanged
        AtomicInteger original = new AtomicInteger(5);
        assertSame("Converter should return the same AtomicInteger instance when given one",
                original, Converter.convert2AtomicInteger(original));

        // Number (Integer) conversion
        AtomicInteger fromInt = Converter.convert2AtomicInteger(Integer.valueOf(10));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer input", 10, fromInt.get());

        // String numeric conversion
        AtomicInteger fromString = Converter.convert2AtomicInteger("20");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 20, fromString.get());

        // Boolean true conversion -> 1
        AtomicInteger fromTrue = Converter.convert2AtomicInteger(Boolean.TRUE);
        assertNotNull("Conversion from Boolean.TRUE should not be null", fromTrue);
        assertEquals("AtomicInteger value for Boolean.TRUE should be 1", 1, fromTrue.get());

        // Boolean false conversion -> 0
        AtomicInteger fromFalse = Converter.convert2AtomicInteger(Boolean.FALSE);
        assertNotNull("Conversion from Boolean.FALSE should not be null", fromFalse);
        assertEquals("AtomicInteger value for Boolean.FALSE should be 0", 0, fromFalse.get());

        // Invalid type should return null (as per current implementation)
        assertNull("Unsupported type should result in null",
                Converter.convert2AtomicInteger(new Object()));
    }
}
