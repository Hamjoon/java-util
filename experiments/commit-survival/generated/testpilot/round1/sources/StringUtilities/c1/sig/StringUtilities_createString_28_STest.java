package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_STest {

    @Test
    public void testCreateString() {
        // Arrange: a string containing characters that are represented differently in UTF‑8 and ISO‑8859‑1
        String original = "Café €";

        // UTF‑8 encoding round‑trip
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String utf8Result = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 round‑trip should reproduce the original string", original, utf8Result);

        // ISO‑8859‑1 cannot represent the Euro sign, so we use a string that is safe for this charset
        String isoString = "Café";
        byte[] isoBytes = isoString.getBytes(StandardCharsets.ISO_8859_1);
        String isoResult = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 round‑trip should reproduce the original string", isoString, isoResult);
    }
}
