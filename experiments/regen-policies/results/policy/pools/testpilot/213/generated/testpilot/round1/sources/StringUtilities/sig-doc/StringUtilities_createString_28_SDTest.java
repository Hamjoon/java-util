package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_SDTest {

    @Test
    public void testCreateString() {
        // Arrange: a known string and its UTF‑8 byte representation
        String original = "Hello, 世界!";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        // Act: use the utility method under test
        String result = StringUtilities.createString(bytes, "UTF-8");

        // Assert: the resulting string must be identical to the original
        assertEquals("The string created from UTF‑8 bytes should match the original", original, result);
    }
}
