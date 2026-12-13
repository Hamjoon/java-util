package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_26_SBDUTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Null input should return null
        assertNull("Null byte array must produce null", StringUtilities.createUTF8String(null));

        // 2. Empty byte array should produce empty string
        assertEquals("Empty byte array must produce empty string",
                "", StringUtilities.createUTF8String(new byte[0]));

        // 3. Simple ASCII string
        String ascii = "The quick brown fox jumps over the lazy dog.";
        byte[] asciiBytes = StringUtilities.getUTF8Bytes(ascii);
        assertEquals("ASCII round‑trip failed",
                ascii, StringUtilities.createUTF8String(asciiBytes));

        // 4. Multilingual string with non‑ASCII characters (Chinese + Emoji)
        String multilingual = "Hello, 世界 🌍";
        byte[] multiBytes = StringUtilities.getUTF8Bytes(multilingual);
        String result = StringUtilities.createUTF8String(multiBytes);
        assertEquals("Multilingual round‑trip failed", multilingual, result);

        // 5. Verify that the returned String is independent of later changes to the source array.
        //    The String instance we already obtained must stay the same even if the original
        //    byte array is mutated afterwards. We do NOT re‑decode the mutated array.
        byte[] mutable = multiBytes.clone();
        String beforeChange = StringUtilities.createUTF8String(mutable);
        // corrupt the underlying byte array
        for (int i = 0; i < mutable.length; i++) {
            mutable[i] = (byte) 0xFF;
        }
        // The previously created String must still equal the original multilingual text.
        assertEquals("String should remain unchanged after source array mutation",
                multilingual, beforeChange);
    }
}
