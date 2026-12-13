package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class StringConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Simple integer input
        AtomicInteger fromInt = StringConversions.toAtomicInteger(123, null);
        assertNotNull("Result should not be null for integer input", fromInt);
        assertEquals("AtomicInteger value should match the integer input", 123, fromInt.get());

        // Numeric string input
        AtomicInteger fromString = StringConversions.toAtomicInteger("456", null);
        assertNotNull("Result should not be null for numeric string input", fromString);
        assertEquals("AtomicInteger value should match the numeric string input", 456, fromString.get());

        // Null input should default to 0 (as per typical conversion semantics)
        AtomicInteger fromNull = StringConversions.toAtomicInteger(null, null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value should be 0 for null input", 0, fromNull.get());

        // Non‑numeric string should cause NumberFormatException
        try {
            StringConversions.toAtomicInteger("not-a-number", null);
            fail("Expected NumberFormatException for non‑numeric string input");
        } catch (NumberFormatException e) {
            // Expected exception
        }
    }
}
