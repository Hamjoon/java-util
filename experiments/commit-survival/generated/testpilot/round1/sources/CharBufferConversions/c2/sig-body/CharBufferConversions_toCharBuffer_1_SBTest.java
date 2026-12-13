package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.CharBuffer;

public class CharBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // ----- successful conversion -----
        CharBuffer original = CharBuffer.allocate(10);
        original.put("hello");
        original.flip();               // position = 0, limit = 5
        original.position(2);          // set a non‑zero position
        original.mark();               // set a mark at position 2
        int originalPos = original.position();
        int originalLimit = original.limit();
        String expected = original.toString(); // remaining characters as a String

        CharBuffer result = CharBufferConversions.toCharBuffer(original, null);

        // result must be a read‑only view
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // content must be identical to the original's remaining characters
        assertEquals("Content of the read‑only buffer differs", expected, result.toString());

        // original buffer's position, limit and mark must be unchanged
        assertEquals("Original position was altered", originalPos, original.position());
        assertEquals("Original limit was altered", originalLimit, original.limit());
        // resetting to the previously set mark should still work
        original.reset();
        assertEquals("Original position after reset is incorrect", originalPos, original.position());

        // ----- failure conversion (non‑CharBuffer) -----
        try {
            CharBufferConversions.toCharBuffer("not a CharBuffer", null);
            fail("Expected ClassCastException when passing a non‑CharBuffer object");
        } catch (ClassCastException expectedException) {
            // expected path
        }
    }
}
