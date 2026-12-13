package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class StringConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLongFromString() {
        // Convert from a numeric String
        AtomicLong result = StringConversions.toAtomicLong("123", null);
        assertNotNull("Result should not be null for a valid numeric String", result);
        assertEquals("AtomicLong value should match the parsed number", 123L, result.get());
    }

    @Test
    public void testToAtomicLongFromExistingAtomicLong() {
        // Pass an existing AtomicLong – should be returned unchanged
        AtomicLong original = new AtomicLong(789L);
        AtomicLong result = StringConversions.toAtomicLong(original, null);
        assertSame("The same AtomicLong instance should be returned when input is already AtomicLong",
                original, result);
    }

    @Test
    public void testToAtomicLongUnsupportedTypeThrowsClassCastException() {
        // The current implementation casts the input to String before validation,
        // therefore an unsupported type results in a ClassCastException.
        try {
            StringConversions.toAtomicLong(new Object(), null);
            fail("Expected ClassCastException for unsupported input type");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }

    @Test
    public void testToAtomicLongNullInputReturnsNull() {
        // When the source value is null the method should return null (or the default if provided)
        AtomicLong result = StringConversions.toAtomicLong(null, null);
        assertNull("Result should be null when input value is null", result);
    }
}
