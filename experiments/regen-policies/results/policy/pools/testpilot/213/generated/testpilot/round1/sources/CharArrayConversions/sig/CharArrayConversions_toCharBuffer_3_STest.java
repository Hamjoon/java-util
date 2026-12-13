package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.CharBuffer;

public class CharArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // null input should return null
        assertNull(CharArrayConversions.toCharBuffer(null, null));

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
