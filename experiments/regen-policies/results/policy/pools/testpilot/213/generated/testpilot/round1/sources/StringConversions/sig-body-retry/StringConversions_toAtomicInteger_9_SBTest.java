package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class StringConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Numeric string input – normal case
        AtomicInteger fromString = StringConversions.toAtomicInteger("123", null);
        assertNotNull("Result should not be null for numeric string input", fromString);
        assertEquals("AtomicInteger value should match the numeric string input", 123, fromString.get());

        // Another numeric string
        AtomicInteger fromAnotherString = StringConversions.toAtomicInteger("456", null);
        assertNotNull("Result should not be null for another numeric string input", fromAnotherString);
        assertEquals("AtomicInteger value should match the second numeric string input", 456, fromAnotherString.get());

        // Null input – the conversion returns null (as per StringConversions contract)
        AtomicInteger fromNull = StringConversions.toAtomicInteger(null, null);
        assertNull("Result should be null for null input", fromNull);

        // Non‑numeric string should cause NumberFormatException
        try {
            StringConversions.toAtomicInteger("not-a-number", null);
            fail("Expected NumberFormatException for non‑numeric string input");
        } catch (NumberFormatException e) {
            // Expected exception
        }
    }
}
