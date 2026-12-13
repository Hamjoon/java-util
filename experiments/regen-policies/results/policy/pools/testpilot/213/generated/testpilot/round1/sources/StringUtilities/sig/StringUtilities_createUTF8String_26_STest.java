package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_26_STest {

    @Test
    public void testCreateUTF8String() {
        // A string containing ASCII, multibyte Unicode characters and an emoji
        String original = "Hello, 世界 🌍!";

        // Convert the string to a UTF‑8 encoded byte array using the library helper
        byte[] utf8Bytes = ByteUtilities.getBytesUTF8(original);

        // Re‑create the string from the byte array via the method under test
        String recreated = StringUtilities.createUTF8String(utf8Bytes);

        // The recreated string must be identical to the original
        assertEquals("The UTF‑8 round‑trip should preserve the original string", original, recreated);

        // An empty byte array should yield an empty string
        assertEquals("Empty byte array should produce empty string", "", StringUtilities.createUTF8String(new byte[0]));

        // A null argument should safely return null (the method is expected to handle null gracefully)
        assertNull("Null input should return null", StringUtilities.createUTF8String(null));
    }
}
