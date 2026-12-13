package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_STest {

    @Test
    public void testCreateString() {
        // Prepare a known string and its UTF‑8 byte representation
        String original = "café";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);

        // 1. Valid encoding – should reconstruct the original string
        String fromUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("String should be correctly reconstructed with UTF-8 encoding", original, fromUtf8);

        // 2. Invalid encoding – the utility is expected to return null rather than throw
        String fromInvalid = StringUtilities.createString(utf8Bytes, "THIS-IS-NOT-A-REAL-ENCODING");
        assertNull("Invalid encoding should result in a null return value", fromInvalid);
    }
}
