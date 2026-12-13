package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteBufferConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – create a writable ByteBuffer with known content and specific position/limit
        ByteBuffer original = ByteBuffer.allocate(10);
        for (int i = 0; i < 10; i++) {
            original.put((byte) i);
        }
        original.flip();               // position = 0, limit = 10
        original.position(2);          // set a non‑zero position
        original.limit(8);             // set a limit smaller than capacity

        // Mock a Converter – the implementation is irrelevant for this method
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, mockConverter);

        // Assert – the returned buffer must be read‑only
        assertTrue("Resulting ByteBuffer should be read‑only", result.isReadOnly());

        // Assert – the content (remaining bytes) must be identical to the original's remaining bytes
        ByteBuffer originalSlice = original.duplicate(); // duplicate to preserve original state
        byte[] expected = new byte[originalSlice.remaining()];
        originalSlice.get(expected);

        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("Content of the read‑only buffer must match the original", expected, actual);

        // Assert – the original buffer's position and limit must remain unchanged
        assertEquals("Original position should stay unchanged", 2, original.position());
        assertEquals("Original limit should stay unchanged", 8, original.limit());

        // Assert – passing a non‑ByteBuffer should throw ClassCastException
        try {
            ByteBufferConversions.toByteBuffer("not a buffer", mockConverter);
            fail("Expected ClassCastException when input is not a ByteBuffer");
        } catch (ClassCastException ignored) {
            // Expected exception
        }
    }
}
