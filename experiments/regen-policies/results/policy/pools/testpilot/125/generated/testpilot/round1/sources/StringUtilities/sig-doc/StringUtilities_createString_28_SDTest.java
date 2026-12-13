package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_SDTest {

    @Test
    public void testCreateString() {
        // Test UTF‑8 encoding with characters outside the ISO‑8859‑1 range
        String originalUtf8 = "Café 漢字";
        byte[] utf8Bytes = originalUtf8.getBytes(StandardCharsets.UTF_8);
        String utf8Result = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 conversion should preserve all characters", originalUtf8, utf8Result);

        // Test ISO‑8859‑1 encoding with characters that are representable in that charset
        String originalIso = "Café";
        byte[] isoBytes = originalIso.getBytes(StandardCharsets.ISO_8859_1);
        String isoResult = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 conversion should preserve characters", originalIso, isoResult);
    }
}
