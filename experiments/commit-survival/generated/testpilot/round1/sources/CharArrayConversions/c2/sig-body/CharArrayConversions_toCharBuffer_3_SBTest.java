package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.CharBuffer;
import org.mockito.Mockito;

public class CharArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange
        char[] original = new char[] { 'a', 'b', 'c' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        CharBuffer buffer = CharArrayConversions.toCharBuffer(original, mockConverter);

        // Assert basic properties
        assertNotNull("Returned CharBuffer should not be null", buffer);
        assertEquals("CharBuffer should have the same length as the source array", original.length, buffer.remaining());
        assertEquals("First character should match", 'a', buffer.get(0));
        assertEquals("Second character should match", 'b', buffer.get(1));
        assertEquals("Third character should match", 'c', buffer.get(2));

        // Verify that the CharBuffer wraps the original array (changes are reflected)
        original[0] = 'z';
        assertEquals("Modification of the original array should be visible in the CharBuffer", 'z', buffer.get(0));

        // Verify that passing a non‑char[] causes a ClassCastException
        try {
            CharArrayConversions.toCharBuffer(new int[]{1,2,3}, mockConverter);
            fail("Expected ClassCastException when passing a non‑char[]");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Verify that passing null throws NullPointerException (CharBuffer.wrap(null) does)
        try {
            CharArrayConversions.toCharBuffer(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
