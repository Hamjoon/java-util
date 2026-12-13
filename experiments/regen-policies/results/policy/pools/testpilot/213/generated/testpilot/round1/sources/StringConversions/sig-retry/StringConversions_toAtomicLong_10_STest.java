package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link StringConversions#toAtomicLong(Object, Converter)}.
 */
public class StringConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // null input should produce a non‑null AtomicLong with value 0 (as per current implementation)
        AtomicLong nullResult = StringConversions.toAtomicLong(null, null);
        assertNotNull("Null source should produce a non‑null AtomicLong", nullResult);
        assertEquals("AtomicLong value for null source should be 0", 0L, nullResult.get());

        // Passing an AtomicLong should return the same instance (no conversion)
        AtomicLong original = new AtomicLong(10L);
        AtomicLong resultFromAtomic = StringConversions.toAtomicLong(original, null);
        assertSame("AtomicLong input should be returned unchanged", original, resultFromAtomic);

        // String that can be parsed as a long
        AtomicLong fromString = StringConversions.toAtomicLong("123", null);
        assertNotNull("String \"123\" should be converted to a non‑null AtomicLong", fromString);
        assertEquals("AtomicLong value from string should be 123", 123L, fromString.get());

        // Long instance
        AtomicLong fromLong = StringConversions.toAtomicLong(Long.valueOf(456L), null);
        assertNotNull("Long input should be converted to a non‑null AtomicLong", fromLong);
        assertEquals("AtomicLong value from Long should be 456", 456L, fromLong.get());

        // Double instance – should be truncated toward zero
        AtomicLong fromDouble = StringConversions.toAtomicLong(Double.valueOf(78.9), null);
        assertNotNull("Double input should be converted to a non‑null AtomicLong", fromDouble);
        assertEquals("AtomicLong value from Double should be truncated to 78", 78L, fromDouble.get());
    }
}
