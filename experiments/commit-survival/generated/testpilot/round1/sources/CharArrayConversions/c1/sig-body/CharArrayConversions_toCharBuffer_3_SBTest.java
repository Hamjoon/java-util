package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange: a normal char[] and a mock Converter (not used by the method)
        char[] source = new char[] { 'x', 'y', 'z' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the char[] to a CharBuffer
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, mockConverter);

        // Assert: the buffer is non‑null, has the same length and content as the source array
        assertNotNull("Returned CharBuffer should not be null", buffer);
        assertEquals("CharBuffer length should match source array length", source.length, buffer.length());
        assertEquals("CharBuffer content should match source array", "xyz", buffer.toString());

        // Verify that passing an object that is not a char[] results in a ClassCastException
        try {
            CharArrayConversions.toCharBuffer("not a char array", mockConverter);
            fail("Expected ClassCastException when passing a non‑char[] object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Verify that passing null results in a NullPointerException (CharBuffer.wrap(null) throws NPE)
        try {
            CharArrayConversions.toCharBuffer(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
