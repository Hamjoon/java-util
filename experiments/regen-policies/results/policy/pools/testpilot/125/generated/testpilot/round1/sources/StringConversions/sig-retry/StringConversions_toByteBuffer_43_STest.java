package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class StringConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer() {
        // null input should return a non‑null empty ByteBuffer (as per current implementation)
        ByteBuffer nullResult = StringConversions.toByteBuffer(null, null);
        assertNotNull("Null input should return an empty ByteBuffer, not null", nullResult);
        assertEquals("Empty ByteBuffer should have zero remaining bytes", 0, nullResult.remaining());

        // byte[] input should be wrapped in a ByteBuffer with identical content
        byte[] byteArray = new byte[] {10, 20, 30, 40};
        ByteBuffer fromArray = StringConversions.toByteBuffer(byteArray, null);
        assertNotNull("Byte array conversion returned null", fromArray);
        assertEquals("ByteBuffer length should match source array length", byteArray.length, fromArray.remaining());
        byte[] extractedFromArray = new byte[fromArray.remaining()];
        fromArray.get(extractedFromArray);
        assertArrayEquals("ByteBuffer content should match the original byte array", byteArray, extractedFromArray);

        // ByteBuffer input should be returned unchanged (same instance)
        ByteBuffer originalBuffer = ByteBuffer.wrap(new byte[] {50, 60, 70});
        ByteBuffer fromBuffer = StringConversions.toByteBuffer(originalBuffer, null);
        assertSame("ByteBuffer input should be returned unchanged", originalBuffer, fromBuffer);

        // String input should be converted to a ByteBuffer containing UTF‑8 bytes of the string
        String text = "Hello, 世界";
        ByteBuffer fromString = StringConversions.toByteBuffer(text, null);
        assertNotNull("String conversion returned null", fromString);
        byte[] expectedStringBytes = text.getBytes(StandardCharsets.UTF_8);
        byte[] actualStringBytes = new byte[fromString.remaining()];
        fromString.get(actualStringBytes);
        assertArrayEquals("String should be encoded as UTF‑8 bytes", expectedStringBytes, actualStringBytes);
    }
}
