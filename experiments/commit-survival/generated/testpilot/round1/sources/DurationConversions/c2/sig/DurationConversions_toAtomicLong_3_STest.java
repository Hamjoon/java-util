package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link DurationConversions#toAtomicLong(Object, Converter)}.
 */
public class DurationConversions_toAtomicLong_3_STest {

    @Test
    public void testToAtomicLong() {
        // 1. null source should yield null result
        assertNull("Converting null should return null", DurationConversions.toAtomicLong(null, null));

        // 2. Converting a Number (Long) should produce an AtomicLong with the same value
        AtomicLong fromLong = DurationConversions.toAtomicLong(42L, null);
        assertNotNull("Result should not be null for a Long input", fromLong);
        assertEquals("AtomicLong value should match the Long input", 42L, fromLong.get());

        // 3. Converting a numeric String should produce an AtomicLong with the parsed value
        AtomicLong fromString = DurationConversions.toAtomicLong("123", null);
        assertNotNull("Result should not be null for a numeric String input", fromString);
        assertEquals("AtomicLong value should match the parsed String", 123L, fromString.get());
    }
}
