package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link Converter#convert2AtomicLong(Object)}.
 */
public class Converter_convert2AtomicLong_37_STest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Direct AtomicLong instance should be converted to an AtomicLong with the same value
        AtomicLong original = new AtomicLong(42L);
        AtomicLong result = Converter.convert2AtomicLong(original);
        assertNotNull("Result must not be null", result);
        assertEquals("AtomicLong value should be preserved", 42L, result.get());

        // 2. Numeric types should be converted to an AtomicLong with the same long value
        assertEquals(7L, Converter.convert2AtomicLong(7).get());               // Integer
        assertEquals(-15L, Converter.convert2AtomicLong(-15L).get());         // Long
        assertEquals(12345L, Converter.convert2AtomicLong(12345.0).get());    // Double
        assertEquals(99L, Converter.convert2AtomicLong(new java.math.BigDecimal("99")).get()); // BigDecimal

        // 3. String representations of numbers should be parsed correctly
        assertEquals(0L, Converter.convert2AtomicLong("0").get());
        assertEquals(123456L, Converter.convert2AtomicLong("123456").get());
        assertEquals(-987L, Converter.convert2AtomicLong("-987").get());

        // 4. Null input should yield null output (no NPE)
        assertNull("Null input must produce null output", Converter.convert2AtomicLong(null));

        // 5. Unsupported type should cause an IllegalArgumentException
        try {
            Converter.convert2AtomicLong(new Object());
            fail("Expected IllegalArgumentException for unsupported conversion source");
        } catch (IllegalArgumentException e) {
            // expected – verify the message mentions the source type
            assertThat(e.getMessage(), Matchers.containsString("Object"));
        }
    }
}
