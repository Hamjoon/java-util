package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SBTest {

    @Test
    public void testGetBytes() {
        // 1. Normal case – UTF-8 encoding
        String text = "Hello, 世界!";
        byte[] expected = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actual = StringUtilities.getBytes(text, "UTF-8");
        assertArrayEquals("Bytes should match the UTF-8 encoding of the string", expected, actual);

        // 2. Null string should return null (regardless of encoding)
        assertNull("Null input string must return null", StringUtilities.getBytes(null, "UTF-8"));

        // 3. Unsupported encoding should throw IllegalArgumentException
        String badEncoding = "UNSUPPORTED_ENCODING_123";
        try {
            StringUtilities.getBytes("test", badEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the bad encoding name",
                    e.getMessage().contains(badEncoding));
        }
    }
}
