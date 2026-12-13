package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_convert2AtomicInteger_36_SDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // Null input should yield a new AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null", fromNull);
        assertEquals("Null conversion should produce 0", 0, fromNull.get());

        // Integer input should be converted to an AtomicInteger with the same value
        AtomicInteger fromInteger = Converter.convert2AtomicInteger(Integer.valueOf(42));
        assertNotNull("Result should not be null", fromInteger);
        assertEquals("Integer conversion failed", 42, fromInteger.get());

        // String numeric input should be parsed and converted
        AtomicInteger fromString = Converter.convert2AtomicInteger("123");
        assertNotNull("Result should not be null", fromString);
        assertEquals("String conversion failed", 123, fromString.get());

        // Passing an AtomicInteger should return an AtomicInteger with the same value
        // (the implementation may create a new instance, so we compare the value rather than identity)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convert2AtomicInteger(original);
        assertNotNull("Result should not be null", fromAtomic);
        assertEquals("AtomicInteger conversion should preserve the value", original.get(), fromAtomic.get());

        // Non‑convertible type should result in an IllegalArgumentException
        try {
            Converter.convert2AtomicInteger(Boolean.TRUE);
            fail("Expected IllegalArgumentException for non‑convertible type");
        } catch (Exception e) {
            assertThat("Exception type mismatch", e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
