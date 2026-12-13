package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SDUTest {

    @Test
    public void testCreateString() {
        // A string containing characters that are representable in UTF‑8 and partially in ISO‑8859‑1
        String original = "Café 漢字";

        // ----- UTF‑8 round‑trip -------------------------------------------------
        byte[] utf8Bytes = StringUtilities.getBytes(original, "UTF-8");
        String utf8Result = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 round‑trip should reproduce the original string", original, utf8Result);

        // ----- ISO‑8859‑1 round‑trip -------------------------------------------
        // Characters not representable in ISO‑8859‑1 are replaced with '?' by the JVM.
        byte[] isoBytes = StringUtilities.getBytes(original, "ISO-8859-1");
        String isoResult = StringUtilities.createString(isoBytes, "ISO-8859-1");
        String expectedIso = new String(isoBytes, java.nio.charset.StandardCharsets.ISO_8859_1);
        assertEquals("ISO‑8859‑1 round‑trip should match Java's default conversion", expectedIso, isoResult);

        // ----- Empty byte array -------------------------------------------------
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createString(empty, "UTF-8");
        assertEquals("Empty byte array should produce an empty string", "", emptyResult);

        // ----- Null byte array --------------------------------------------------
        String nullResult = StringUtilities.createString(null, "UTF-8");
        assertNull("Null byte array should produce null", nullResult);
    }
}
