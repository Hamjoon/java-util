package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.nio.CharBuffer;

import static org.junit.Assert.*;

public class CharArrayConversions_toCharBuffer_3_STest {

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullInput_ThrowsNPE() {
        // The implementation does not accept a null source, so it should throw NPE.
        CharArrayConversions.toCharBuffer(null, null);
    }

    @Test
    public void testToCharBuffer_WithValidInputs() {
        // char[] input should be wrapped in a CharBuffer with identical content
        char[] chars = {'a', 'b', 'c'};
        CharBuffer cbFromArray = CharArrayConversions.toCharBuffer(chars, null);
        assertNotNull(cbFromArray);
        assertEquals(3, cbFromArray.length());
        assertEquals('a', cbFromArray.get(0));
        assertEquals('b', cbFromArray.get(1));
        assertEquals('c', cbFromArray.get(2));

        // String input should be converted to a CharBuffer containing the same characters
        String str = "hello";
        CharBuffer cbFromString = CharArrayConversions.toCharBuffer(str, null);
        assertNotNull(cbFromString);
        assertEquals(str, cbFromString.toString());

        // CharBuffer input should be returned unchanged (same instance)
        CharBuffer original = CharBuffer.wrap(new char[]{'x', 'y'});
        CharBuffer cbFromBuffer = CharArrayConversions.toCharBuffer(original, null);
        assertSame(original, cbFromBuffer);
    }
}
