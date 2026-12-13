package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.CharBuffer;

public class CharBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Create a writable CharBuffer with known content
        CharBuffer original = CharBuffer.allocate(10);
        original.put("hello");
        original.flip(); // prepare for reading: position=0, limit=5

        int originalPos = original.position();
        int originalLim = original.limit();

        // Mock a Converter – the method under test does not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Call the method under test
        CharBuffer result = CharBufferConversions.toCharBuffer(original, mockConverter);

        // 1. The returned buffer must be read‑only
        assertTrue("Result buffer should be read‑only", result.isReadOnly());

        // 2. Content must be identical to the original buffer
        assertEquals("Remaining characters should match", original.remaining(), result.remaining());
        assertEquals("String representation should match", original.toString(), result.toString());

        // 3. Original buffer's position and limit must remain unchanged
        assertEquals("Original position should be unchanged", originalPos, original.position());
        assertEquals("Original limit should be unchanged", originalLim, original.limit());

        // 4. The read‑only buffer shares the underlying data – changes in the original are visible
        original.put(0, 'J'); // change first character from 'h' to 'J'
        assertEquals("Read‑only buffer should reflect underlying data change", 'J', result.get(0));

        // 5. Passing a non‑CharBuffer should result in a ClassCastException
        try {
            CharBufferConversions.toCharBuffer("not a buffer", mockConverter);
            fail("Expected ClassCastException when passing a non‑CharBuffer");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
