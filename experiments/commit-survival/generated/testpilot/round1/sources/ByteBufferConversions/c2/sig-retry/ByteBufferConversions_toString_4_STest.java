package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // null input should throw NullPointerException (the implementation does not accept null)
        assertThrows(NullPointerException.class,
                () -> ByteBufferConversions.toString(null, null));

        // Already a String should be returned unchanged
        String original = "already a string";
        assertSame(original, ByteBufferConversions.toString(original, null));

        // CharSequence (StringBuilder) should be converted via toString()
        StringBuilder sb = new StringBuilder("char sequence");
        assertEquals("char sequence", ByteBufferConversions.toString(sb, null));

        // byte[] should be interpreted as UTF‑8 text
        byte[] bytes = "byte array".getBytes(StandardCharsets.UTF_8);
        assertEquals("byte array", ByteBufferConversions.toString(bytes, null));

        // ByteBuffer should be read from its current position to limit using UTF‑8
        ByteBuffer buffer = ByteBuffer.wrap("byte buffer".getBytes(StandardCharsets.UTF_8));
        // simulate a partially read buffer (position moved forward)
        buffer.position(5);
        buffer.limit(buffer.capacity());
        // Expected string is the remaining bytes from position 5 ("buffer")
        assertEquals("buffer", ByteBufferConversions.toString(buffer, null));

        // Reset buffer to start and verify full content conversion
        buffer.rewind();
        assertEquals("byte buffer", ByteBufferConversions.toString(buffer, null));
    }
}
