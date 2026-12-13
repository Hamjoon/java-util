package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SDUTest {

    @Test
    public void testGetBytes() throws Exception {
        // 1. Verify correct byte conversion for a known encoding (ISO‑8859‑1)
        String text = "café"; // contains a character outside ASCII
        byte[] expectedIso = text.getBytes("ISO-8859-1");
        byte[] actualIso = StringUtilities.getBytes(text, "ISO-8859-1");
        assertArrayEquals("Bytes for ISO-8859-1 should match", expectedIso, actualIso);

        // 2. Verify that a null String returns an empty byte array (not null)
        byte[] nullResult = StringUtilities.getBytes(null, "UTF-8");
        assertNotNull("Result for null input should not be null", nullResult);
        assertEquals("Result for null input should be empty", 0, nullResult.length);

        // 3. Verify that an unsupported encoding results in an IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }
    }
}
