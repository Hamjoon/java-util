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

        // 3. Convert from an existing AtomicLong (should return an equal value, not necessarily the same instance)
        AtomicLong original = new AtomicLong(789L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertNotNull("Conversion from AtomicLong should not be null", fromAtomic);
        assertEquals("AtomicLong value should match original value", original.get(), fromAtomic.get());

        // 4. Convert from null (should return null)
        assertNull("Conversion from null should return null", Converter.convert2AtomicLong(null));

        // 5. Convert from an unsupported type (should throw IllegalArgumentException)
        try {
            Converter.convert2AtomicLong(Boolean.TRUE);
            fail("Expected IllegalArgumentException when converting unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
            assertTrue("Exception message should indicate conversion failure",
                       e.getMessage() != null && e.getMessage().toLowerCase().contains("cannot convert"));
        }
    }
}
