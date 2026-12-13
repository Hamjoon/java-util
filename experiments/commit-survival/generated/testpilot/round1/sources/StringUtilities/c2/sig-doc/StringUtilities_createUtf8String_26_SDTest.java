package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_SDTest {

    @Test
    public void testCreateUtf8String() {
        // 1. Normal UTF‑8 string with ASCII and multibyte characters
        String original = "Cedar © ™ 漢字";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String fromUtility = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("The utility should correctly decode UTF‑8 bytes", original, fromUtility);

        // 2. Empty byte array should produce an empty string
        assertEquals("Empty byte array must yield empty string",
                     "", StringUtilities.createUtf8String(new byte[0]));

        // 3. Null argument – the implementation is expected to throw NPE
        try {
            StringUtilities.createUtf8String(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
