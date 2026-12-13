package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;

public class CharBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Prepare a writable CharBuffer with known content
        CharBuffer original = CharBuffer.allocate(10);
        original.put("hello");
        original.flip();               // position = 0, limit = 5
        original.mark();               // set a mark at position 0
        int originalPos = original.position();
        int originalLimit = original.limit();

        // Call the method under test
        CharBuffer result = CharBufferConversions.toCharBuffer(original, null);

        // The returned buffer must be read‑only
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // The original buffer must remain unchanged (position, limit, mark)
        assertEquals("Original position should be unchanged", originalPos, original.position());
        assertEquals("Original limit should be unchanged", originalLimit, original.limit());
        // reset() will succeed only if the mark is still present
        original.reset();
        assertEquals("Original position after reset should be the marked position", originalPos, original.position());

        // The content of the read‑only buffer must match the original content
        char[] read = new char[originalLimit];
        result.get(read);
        assertEquals("Content of the read‑only buffer must match original", "hello", new String(read));
    }
}
