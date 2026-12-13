package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.CharBuffer;
import java.nio.ReadOnlyBufferException;

public class CharBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Prepare a mutable CharBuffer with known content and state
        CharBuffer mutable = CharBuffer.wrap(new char[]{'a', 'b', 'c', 'd'});
        mutable.position(1);   // point to 'b'
        mutable.limit(3);      // limit at 'c' (so remaining = "bc")

        // Call the method under test
        CharBuffer result = CharBufferConversions.toCharBuffer(mutable, null);

        // Verify that the returned buffer is read‑only
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // Verify that the content (remaining characters) matches the original buffer's view
        assertEquals("Remaining characters should be 'bc'", "bc", result.toString());

        // Verify that the original buffer's position and limit are unchanged
        assertEquals("Original buffer position should remain unchanged", 1, mutable.position());
        assertEquals("Original buffer limit should remain unchanged", 3, mutable.limit());

        // Attempting to modify the read‑only buffer must throw ReadOnlyBufferException
        try {
            result.put('x');
            fail("Expected ReadOnlyBufferException when writing to a read‑only CharBuffer");
        } catch (ReadOnlyBufferException expected) {
            // expected path
        }

        // Verify that passing a non‑CharBuffer object results in a ClassCastException
        Object notABuffer = new Object();
        try {
            CharBufferConversions.toCharBuffer(notABuffer, null);
            fail("Expected ClassCastException when passing a non‑CharBuffer object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
