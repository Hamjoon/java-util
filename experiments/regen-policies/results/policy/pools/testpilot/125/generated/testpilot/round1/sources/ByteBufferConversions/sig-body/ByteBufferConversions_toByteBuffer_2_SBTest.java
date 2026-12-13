package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a writable ByteBuffer with known content
        Converter mockConverter = Mockito.mock(Converter.class);
        ByteBuffer original = ByteBuffer.allocate(5);
        original.put(new byte[]{10, 20, 30, 40, 50});
        original.flip(); // position = 0, limit = 5

        // Act – invoke the conversion method
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, mockConverter);

        // Assert – a new read‑only buffer is returned
        assertNotSame("Result should be a different instance", original, result);
        assertTrue("Resulting buffer must be read‑only", result.isReadOnly());

        // Assert – content is identical and positions are unchanged
        assertEquals("Remaining bytes should match", original.remaining(), result.remaining());
        for (int i = 0; i < original.remaining(); i++) {
            assertEquals("Byte at index " + i + " differs", original.get(i), result.get(i));
        }
        assertEquals("Original buffer position must remain unchanged", 0, original.position());

        // Assert – passing a non‑ByteBuffer should throw ClassCastException
        try {
            ByteBufferConversions.toByteBuffer("not a buffer", mockConverter);
            fail("Expected ClassCastException when converting a non‑ByteBuffer object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
