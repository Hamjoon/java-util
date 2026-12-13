package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getBytes_25_SBDTest {

    @Test
    public void testGetBytes() {
        // 1. Normal conversion with a guaranteed encoding (UTF-8)
        String original = "café";
        byte[] expectedUtf8 = original.getBytes(StandardCharsets.UTF_8);
        byte[] actualUtf8 = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("UTF-8 conversion should match JDK result", expectedUtf8, actualUtf8);

        // 2. Null input should return null (no NPE)
        assertNull("Null string should return null", StringUtilities.getBytes(null, "UTF-8"));

        // 3. Unsupported encoding should result in IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Encoding (UNSUPPORTED-ENCODING) is not supported"));
        }
    }
}
