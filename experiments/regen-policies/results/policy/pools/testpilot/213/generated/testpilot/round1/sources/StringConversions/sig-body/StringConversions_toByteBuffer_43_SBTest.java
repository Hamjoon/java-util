package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class StringConversions_toByteBuffer_43_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple String that will be converted to a ByteBuffer
        String input = "Hello, World!";

        // Act – invoke the method under test (using the default converter by passing null)
        ByteBuffer buffer = StringConversions.toByteBuffer(input, null);

        // Assert – the buffer must not be null
        assertNotNull("ByteBuffer should not be null", buffer);

        // The expected byte representation of the input string (UTF‑8)
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);

        // The buffer returned by toByteBuffer is a wrapper around the byte array,
        // therefore its backing array must be exactly the expected array.
        assertArrayEquals("ByteBuffer backing array should match expected bytes", expected, buffer.array());

        // The buffer's position should start at 0 and its limit should equal the length of the array.
        assertEquals("Buffer position should be 0", 0, buffer.position());
        assertEquals("Buffer limit should equal the length of the byte array", expected.length, buffer.limit());

        // Consuming the buffer should yield the same bytes.
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals("Consumed bytes should match expected bytes", expected, actual);
    }
}
