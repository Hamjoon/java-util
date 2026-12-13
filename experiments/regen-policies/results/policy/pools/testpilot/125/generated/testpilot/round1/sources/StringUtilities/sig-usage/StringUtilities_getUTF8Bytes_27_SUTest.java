package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SUTest {

    @Test
    public void testGetUTF8Bytes() {
        // A string containing ASCII, Latin-1, CJK, and an emoji to cover 1‑, 2‑, 3‑ and 4‑byte UTF‑8 sequences
        String original = "Hello, Café 世界 🌍";

        // Obtain the bytes using the method under test
        byte[] actualBytes = StringUtilities.getUTF8Bytes(original);

        // Obtain the expected bytes using the JDK's UTF‑8 encoder
        byte[] expectedBytes = original.getBytes(StandardCharsets.UTF_8);

        // Verify that the two byte arrays are identical
        assertArrayEquals("UTF‑8 byte representation should match the JDK standard", expectedBytes, actualBytes);
    }
}
