package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteBufferConversions#toCharArray(Object, Converter)}.
 */
public class ByteBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // 1. Convert a ByteBuffer containing UTF‑8 bytes of a String – should decode to the same characters.
        ByteBuffer stringBuffer = ByteBuffer.wrap("test".getBytes(StandardCharsets.UTF_8));
        char[] fromString = ByteBufferConversions.toCharArray(stringBuffer, null);
        assertArrayEquals(new char[]{'t', 'e', 's', 't'}, fromString);

        // 2. Convert another ByteBuffer containing UTF‑8 bytes – should decode to the same characters.
        ByteBuffer buffer = ByteBuffer.wrap("abc".getBytes(StandardCharsets.UTF_8));
        char[] fromBuffer = ByteBufferConversions.toCharArray(buffer, null);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, fromBuffer);

        // 3. Null input should result in null output (no NPE).
        assertNull(ByteBufferConversions.toCharArray(null, null));
    }
}
