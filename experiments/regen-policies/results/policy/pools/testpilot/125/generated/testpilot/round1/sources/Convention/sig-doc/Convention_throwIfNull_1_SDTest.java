package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SDTest {

    @Test
    public void testThrowIfNull() {
        // 1. Non‑null value with a valid message – should NOT throw.
        try {
            Convention.throwIfNull(new Object(), "valid message");
        } catch (Exception e) {
            fail("Unexpected exception for non‑null value: " + e);
        }

        // 2. Null value with a valid message – should throw IllegalArgumentException with that message.
        try {
            Convention.throwIfNull(null, "null value message");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null value message", e.getMessage());
        }

        // 3. Null value with a null message – should throw IllegalArgumentException (message may be null).
        try {
            Convention.throwIfNull(null, null);
            fail("Expected IllegalArgumentException for null message");
        } catch (IllegalArgumentException e) {
            // Message may be null; just verify the type.
            assertNull(e.getMessage());
        }

        // 4. Null value with an empty message – should throw IllegalArgumentException.
        try {
            Convention.throwIfNull(null, "");
            fail("Expected IllegalArgumentException for empty message");
        } catch (IllegalArgumentException e) {
            assertEquals("", e.getMessage());
        }

        // 5. Non‑null value with a null message – should still throw IllegalArgumentException because the message is invalid.
        try {
            Convention.throwIfNull(new Object(), null);
            fail("Expected IllegalArgumentException for null message even when value is non‑null");
        } catch (IllegalArgumentException e) {
            assertNull(e.getMessage());
        }

        // 6. Non‑null value with an empty message – should throw IllegalArgumentException because the message is invalid.
        try {
            Convention.throwIfNull(new Object(), "");
            fail("Expected IllegalArgumentException for empty message even when value is non‑null");
        } catch (IllegalArgumentException e) {
            assertEquals("", e.getMessage());
        }
    }
}
