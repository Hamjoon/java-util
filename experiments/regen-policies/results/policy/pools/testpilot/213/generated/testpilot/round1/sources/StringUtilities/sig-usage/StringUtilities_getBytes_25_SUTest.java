package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.UnsupportedEncodingException;

public class StringUtilities_getBytes_25_SUTest {

    @Test
    public void testGetBytes() throws Exception {
        // A string containing a character that is encoded differently in UTF‑8 and ISO‑8859‑1
        String sample = "café";

        // UTF‑8 encoding – compare with Java's built‑in conversion
        byte[] utf8Result = StringUtilities.getBytes(sample, "UTF-8");
        byte[] utf8Expected = sample.getBytes("UTF-8");
        assertArrayEquals("UTF‑8 bytes should match the JDK implementation", utf8Expected, utf8Result);

        // ISO‑8859‑1 encoding – compare with Java's built‑in conversion
        byte[] isoResult = StringUtilities.getBytes(sample, "ISO-8859-1");
        byte[] isoExpected = sample.getBytes("ISO-8859-1");
        assertArrayEquals("ISO‑8859‑1 bytes should match the JDK implementation", isoExpected, isoResult);

        // Unsupported encoding – the method should propagate UnsupportedEncodingException
        try {
            StringUtilities.getBytes(sample, "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected UnsupportedEncodingException for an unknown charset");
        } catch (UnsupportedEncodingException e) {
            // Expected path – test passes
        }
    }
}
