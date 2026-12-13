package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toCharBuffer_41_STest {

    @Test
    public void testToCharBuffer() {
        // 1. When the source is already a CharBuffer, the method should return a CharBuffer
        //    whose content matches the original.  The implementation does not guarantee the
        //    same instance, so we compare the contents instead of using assertSame.
        CharBuffer original = CharBuffer.wrap("hello");
        CharBuffer resultFromCharBuffer = StringConversions.toCharBuffer(original, null);
        assertNotNull("Result should not be null when a CharBuffer is supplied", resultFromCharBuffer);
        assertEquals("Content of the returned CharBuffer should match the original",
                     original.toString(), resultFromCharBuffer.toString());

        // 2. When the source is a String, a CharBuffer wrapping the same characters should be produced.
        String sourceString = "world";
        CharBuffer resultFromString = StringConversions.toCharBuffer(sourceString, null);
        assertNotNull("Result should not be null for a non‑null String", resultFromString);
        assertEquals("CharBuffer content should match the original String", sourceString, resultFromString.toString());

        // 3. When the source is a char[], a CharBuffer wrapping that array should be produced.
        char[] sourceArray = new char[] {'a', 'b', 'c'};
        CharBuffer resultFromArray = StringConversions.toCharBuffer(sourceArray, null);
        assertNotNull("Result should not be null for a non‑null char[]", resultFromArray);
        assertEquals("CharBuffer content should match the original char[]", "abc", resultFromArray.toString());

        // 4. When the source is null, the method should return null.
        CharBuffer resultFromNull = StringConversions.toCharBuffer(null, null);
        assertNull("Result should be null when the source object is null", resultFromNull);

        // 5. For any other object type, the provided Converter should be used to obtain a String,
        //    which is then wrapped in a CharBuffer.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(String.class))).thenReturn("123");

        CharBuffer resultFromOther = StringConversions.toCharBuffer(123, mockConverter);
        assertNotNull("Result should not be null when conversion succeeds", resultFromOther);
        assertEquals("CharBuffer content should reflect the Converter's String result", "123", resultFromOther.toString());

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(123, String.class);
    }
}
