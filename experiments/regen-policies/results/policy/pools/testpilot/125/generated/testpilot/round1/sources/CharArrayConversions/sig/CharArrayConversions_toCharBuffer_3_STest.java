package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toCharBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // 1. Null source should return null (converter is irrelevant)
        assertNull(CharArrayConversions.toCharBuffer(null, null));

        // 2. When the source is already a CharBuffer it should be returned unchanged
        CharBuffer original = CharBuffer.wrap(new char[]{'a', 'b', 'c'});
        CharBuffer same = CharArrayConversions.toCharBuffer(original, null);
        assertSame("CharBuffer instance should be returned unchanged", original, same);

        // 3. Convert a char[] into a CharBuffer
        char[] charArray = new char[]{'x', 'y', 'z'};
        CharBuffer fromArray = CharArrayConversions.toCharBuffer(charArray, null);
        assertNotNull("Conversion from char[] must not be null", fromArray);
        assertEquals("Content of CharBuffer from char[] must match", CharBuffer.wrap(charArray).toString(), fromArray.toString());

        // 4. Convert a String into a CharBuffer
        String sourceString = "hello world";
        CharBuffer fromString = CharArrayConversions.toCharBuffer(sourceString, null);
        assertNotNull("Conversion from String must not be null", fromString);
        assertEquals("Content of CharBuffer from String must match", sourceString, fromString.toString());

        // 5. When the source type is not directly supported, the method should delegate to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        CharBuffer delegatedBuffer = CharBuffer.wrap(new char[]{'q', 'w', 'e'});
        Mockito.when(mockConverter.convert(customObject, CharBuffer.class)).thenReturn(delegatedBuffer);

        CharBuffer fromCustom = CharArrayConversions.toCharBuffer(customObject, mockConverter);
        assertSame("Result should be the buffer returned by the mock Converter", delegatedBuffer, fromCustom);
        Mockito.verify(mockConverter).convert(customObject, CharBuffer.class);
    }
}
