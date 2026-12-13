package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_26_SDUTest {

    @Test
    public void testCreateUTF8String() {
        // Normal string with ASCII, non‑ASCII and emoji characters
        String original = "Hello, 世界 🌍!";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("Round‑trip conversion should preserve the original string", original, roundTrip);

        // Empty byte array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty byte array must yield empty string", "", StringUtilities.createUTF8String(empty));

        // Null input – the utility is expected to throw NPE (consistent with typical JDK behaviour)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
