package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_26_SUTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Normal round‑trip conversion with ASCII and non‑ASCII characters
        String original = "Hello, 世界 🌍!";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("Round‑trip UTF‑8 conversion should preserve the original string",
                     original, roundTrip);

        // 2. Empty byte array should yield an empty string
        byte[] emptyBytes = new byte[0];
        String emptyResult = StringUtilities.createUTF8String(emptyBytes);
        assertEquals("Empty byte array should produce an empty string", "", emptyResult);

        // 3. Null argument – the method is expected to throw NullPointerException
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
