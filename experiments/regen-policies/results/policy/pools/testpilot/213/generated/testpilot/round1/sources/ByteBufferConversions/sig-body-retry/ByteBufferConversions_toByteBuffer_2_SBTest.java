package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

public class ByteBufferConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Prepare a writable ByteBuffer with known content and state
        ByteBuffer original = ByteBuffer.allocate(10);
        for (int i = 0; i < original.capacity(); i++) {
            original.put((byte) i);
        }
        // set a non‑default position and limit
        original.position(2);
        original.limit(8);
        // remember the state for later verification
        final int originalPos = original.position();
        final int originalLim = original.limit();

        // Mock a Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Call the method under test
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, mockConverter);

        // 1. The returned buffer must be a *different* instance
        assertNotSame("Result should be a new buffer instance", original, result);

        // 2. It must be read‑only
        assertTrue("Resulting ByteBuffer must be read‑only", result.isReadOnly());

        // 3. Capacity must be unchanged
        assertEquals("Capacity should be preserved", original.capacity(), result.capacity());

        // 4. Position and limit must be the same as the original at the time of conversion
        assertEquals("Position should be preserved", originalPos, result.position());
        assertEquals("Limit should be preserved", originalLim, result.limit());

        // 5. The original buffer's state must not have been altered by the conversion
        assertEquals("Original position must remain unchanged", originalPos, original.position());
        assertEquals("Original limit must remain unchanged", originalLim, original.limit());

        // 6. Content must be identical (the buffers share the same backing array)
        //    Use duplicates so we can read the whole capacity without disturbing the original state.
        ByteBuffer originalDup = original.duplicate()
                                          .position(0)
                                          .limit(original.capacity());
        ByteBuffer resultDup = result.duplicate()
                                    .position(0)
                                    .limit(result.capacity());

        for (int i = 0; i < original.capacity(); i++) {
            assertEquals("Byte at index " + i + " must match", originalDup.get(i), resultDup.get(i));
        }

        // 7. Verify that passing a non‑ByteBuffer argument results in a ClassCastException
        try {
            ByteBufferConversions.toByteBuffer("not a buffer", mockConverter);
            fail("Expected ClassCastException when converting a non‑ByteBuffer object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
