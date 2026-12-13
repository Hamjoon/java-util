package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class StringConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer() {
        // null input should return null
        assertNull(StringConversions.toByteBuffer(null, null));

        // byte[] input should be wrapped in a ByteBuffer with identical content
        byte[] byteArray = new byte[] {10, 20, 30, 40};
        ByteBuffer fromArray = StringConversions.toByteBuffer(byteArray, null);
        assertNotNull(fromArray);
        assertEquals(byteArray.length, fromArray.remaining());
        byte[] extractedFromArray = new byte[fromArray.remaining()];
        fromArray.get(extractedFromArray);
        assertArrayEquals(byteArray, extractedFromArray);

        // ByteBuffer input should be returned unchanged (same instance)
        ByteBuffer originalBuffer = ByteBuffer.wrap(new byte[] {50, 60, 70});
        ByteBuffer fromBuffer = StringConversions.toByteBuffer(originalBuffer, null);
        assertSame("ByteBuffer input should be returned unchanged", originalBuffer, fromBuffer);

        // String input should be converted to a ByteBuffer containing UTF‑8 bytes of the string
        String text = "Hello, 世界";
        ByteBuffer fromString = StringConversions.toByteBuffer(text, null);
        assertNotNull(fromString);
        byte[] expectedStringBytes = text.getBytes(StandardCharsets.UTF_8);
        byte[] actualStringBytes = new byte[fromString.remaining()];
        fromString.get(actualStringBytes);
        assertArrayEquals("String should be encoded as UTF‑8 bytes", expectedStringBytes, actualStringBytes);
    }
}
