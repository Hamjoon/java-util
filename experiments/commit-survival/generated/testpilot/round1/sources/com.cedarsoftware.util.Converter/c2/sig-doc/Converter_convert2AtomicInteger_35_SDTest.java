package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_35_SDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // null should produce an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value for null input should be 0", 0, fromNull.get());

        // Integer input
        AtomicInteger fromInteger = Converter.convert2AtomicInteger(Integer.valueOf(42));
        assertEquals("AtomicInteger value should match Integer input", 42, fromInteger.get());

        // String numeric input
        AtomicInteger fromString = Converter.convert2AtomicInteger("123");
        assertEquals("AtomicInteger value should match numeric String input", 123, fromString.get());

        // Boolean true input (should be 1)
        AtomicInteger fromTrue = Converter.convert2AtomicInteger(Boolean.TRUE);
        assertEquals("AtomicInteger value for Boolean.TRUE should be 1", 1, fromTrue.get());

        // Boolean false input (should be 0)
        AtomicInteger fromFalse = Converter.convert2AtomicInteger(Boolean.FALSE);
        assertEquals("AtomicInteger value for Boolean.FALSE should be 0", 0, fromFalse.get());

        // Existing AtomicInteger input (value should be preserved)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convert2AtomicInteger(original);
        assertEquals("AtomicInteger value should be preserved from existing instance", 7, fromAtomic.get());
    }
}
