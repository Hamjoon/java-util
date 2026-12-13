package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class StringConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Convert from a numeric String
        AtomicLong fromString = StringConversions.toAtomicLong("123", null);
        assertNotNull("Result should not be null for a valid numeric String", fromString);
        assertEquals("AtomicLong value should match the parsed number", 123L, fromString.get());

        // 2. Convert from a Number (Long)
        AtomicLong fromLong = StringConversions.toAtomicLong(Long.valueOf(456L), null);
        assertNotNull("Result should not be null for a Long input", fromLong);
        assertEquals("AtomicLong value should match the Long value", 456L, fromLong.get());

        // 3. Pass an existing AtomicLong – should be returned unchanged
        AtomicLong original = new AtomicLong(789L);
        AtomicLong fromAtomic = StringConversions.toAtomicLong(original, null);
        assertSame("The same AtomicLong instance should be returned when input is already AtomicLong", original, fromAtomic);

        // 4. Unsupported type should cause IllegalArgumentException
        try {
            StringConversions.toAtomicLong(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
