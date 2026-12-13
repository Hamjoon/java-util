package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_37_STest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Convert from a Long
        Long longValue = 123L;
        AtomicLong fromLong = Converter.convert2AtomicLong(longValue);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match Long input", longValue.longValue(), fromLong.get());

        // 2. Convert from a numeric String
        String stringValue = "456";
        AtomicLong fromString = Converter.convert2AtomicLong(stringValue);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicLong value should match numeric String input", 456L, fromString.get());

        // 3. Convert from an existing AtomicLong (should return the same instance)
        AtomicLong original = new AtomicLong(789L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertSame("Conversion from AtomicLong should return the same instance", original, fromAtomic);

        // 4. Convert from null (should return null)
        assertNull("Conversion from null should return null", Converter.convert2AtomicLong(null));

        // 5. Convert from an unsupported type (should throw IllegalArgumentException)
        try {
            Converter.convert2AtomicLong(Boolean.TRUE);
            fail("Expected IllegalArgumentException when converting unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
            assertTrue(e.getMessage().contains("cannot convert"));
        }
    }
}
