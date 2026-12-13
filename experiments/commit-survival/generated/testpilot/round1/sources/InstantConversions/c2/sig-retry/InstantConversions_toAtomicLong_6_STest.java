package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class InstantConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong_WithInstant() {
        // Convert a java.time.Instant (epoch milli) to AtomicLong
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        AtomicLong atomicFromInstant = InstantConversions.toAtomicLong(instant, null);
        assertNotNull("AtomicLong should not be null for Instant input", atomicFromInstant);
        assertEquals("AtomicLong value should match Instant epoch milli",
                123_456_789L, atomicFromInstant.get());
    }

    @Test
    public void testToAtomicLong_WithNull() {
        // Null input should result in null output (no conversion)
        AtomicLong atomicFromNull = InstantConversions.toAtomicLong(null, null);
        assertNull("AtomicLong should be null when input is null", atomicFromNull);
    }

    @Test
    public void testToAtomicLong_WithInvalidType() {
        // Passing a type that is not an Instant should not cause a ClassCastException;
        // the method is expected to return null for unsupported types.
        // If the implementation throws, the test will fail, highlighting the issue.
        Object unsupported = Long.valueOf(42L);
        AtomicLong result = null;
        try {
            result = InstantConversions.toAtomicLong(unsupported, null);
        } catch (ClassCastException e) {
            fail("Method should handle unsupported types gracefully, but threw: " + e);
        }
        assertNull("AtomicLong should be null for unsupported input types", result);
    }
}
