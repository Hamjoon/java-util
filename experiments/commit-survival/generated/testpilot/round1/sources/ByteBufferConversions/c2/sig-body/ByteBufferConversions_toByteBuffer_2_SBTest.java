package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteBufferConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange: create a writable ByteBuffer with known content
        ByteBuffer original = ByteBuffer.allocate(10);
        original.put((byte) 1);
        original.put((byte) 2);
        original.flip(); // position = 0, limit = 2

        int originalPos = original.position();
        int originalLim = original.limit();

        // Mock a Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, mockConverter);

        // Assert: the returned buffer is read‑only
        assertTrue("Resulting buffer should be read‑only", result.isReadOnly());

        // Assert: the original buffer's position and limit are unchanged
        assertEquals("Original position should remain unchanged", originalPos, original.position());
        assertEquals("Original limit should remain unchanged", originalLim, original.limit());

        // Assert: the content of the returned buffer matches the original
        assertEquals("First byte should match", original.get(0), result.get(0));
        assertEquals("Second byte should match", original.get(1), result.get(1));

        // Assert: attempts to modify the read‑only buffer throw ReadOnlyBufferException
        try {
            result.put((byte) 3);
            fail("Expected ReadOnlyBufferException when writing to a read‑only buffer");
        } catch (ReadOnlyBufferException expected) {
            // expected exception
        }

        // Assert: passing a non‑ByteBuffer object results in ClassCastException
        try {
            ByteBufferConversions.toByteBuffer("not a buffer", mockConverter);
            fail("Expected ClassCastException when passing a non‑ByteBuffer object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
