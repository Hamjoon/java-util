package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;

public class StringUtilities_createString_28_STest {

    @Test
    public void testCreateString() {
        // Normal case – UTF‑8 encoding
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String hello = StringUtilities.createString(helloBytes, "UTF-8");
        assertEquals("hello", hello);

        // Null encoding – should fall back to platform default (same as new String(byte[]))
        // StringUtilities.createString does not accept a null charset name, so we use the
        // platform default charset name instead.
        String helloDefault = StringUtilities.createString(helloBytes, Charset.defaultCharset().name());
        assertEquals(new String(helloBytes), helloDefault);

        // Empty byte array – should produce an empty string regardless of encoding
        byte[] empty = new byte[0];
        String emptyStr = StringUtilities.createString(empty, "UTF-8");
        assertEquals("", emptyStr);
    }
}
