package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_convert2AtomicInteger_36_STest {

    @Test
    public void testConvert2AtomicInteger() {
        // null input should return a new AtomicInteger with value 0 (as per current implementation)
        AtomicInteger nullResult = Converter.convert2AtomicInteger(null);
        assertNotNull("Conversion of null should return a non‑null AtomicInteger", nullResult);
        assertEquals("AtomicInteger created from null should have value 0", 0, nullResult.get());

        // Input that is already an AtomicInteger should be returned unchanged
        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger same = Converter.convert2AtomicInteger(original);
        assertSame("Should return the same AtomicInteger instance", original, same);

        // Convert from an Integer
        AtomicInteger fromInt = Converter.convert2AtomicInteger(Integer.valueOf(5));
        assertNotNull("Conversion from Integer must not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer source", 5, fromInt.get());

        // Convert from a numeric String
        AtomicInteger fromString = Converter.convert2AtomicInteger("123");
        assertNotNull("Conversion from numeric String must not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String source", 123, fromString.get());

        // Conversion of an unsupported type should throw an exception (any RuntimeException is acceptable)
        try {
            Converter.convert2AtomicInteger(new Object());
            fail("Expected an exception when converting an unsupported type");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific; we only assert that it is a RuntimeException
            assertThat(e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
