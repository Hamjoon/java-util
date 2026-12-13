package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

public class CharBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // Create a mock Converter – it should never be invoked for the cases we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a String (via CharBuffer) to a char array.
        String str = "Hello";
        CharBuffer bufferFromString = CharBuffer.wrap(str);
        char[] fromString = CharBufferConversions.toCharArray(bufferFromString, mockConverter);
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, fromString);

        // 2. Convert an existing char[] (via CharBuffer) – the method should return a new array
        //    with the same contents (the original array instance is not returned because the
        //    conversion works on a CharBuffer view of the data).
        char[] source = new char[]{'a', 'b', 'c'};
        CharBuffer bufferFromArray = CharBuffer.wrap(source);
        char[] fromCharArray = CharBufferConversions.toCharArray(bufferFromArray, mockConverter);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, fromCharArray);
        // The returned array should not be the same instance as the source array.
        assertNotSame("Should not return the original char[] instance", source, fromCharArray);

        // 3. Convert a java.nio.CharBuffer to a char array.
        CharBuffer buffer = CharBuffer.wrap(new char[]{'x', 'y', 'z'});
        char[] fromBuffer = CharBufferConversions.toCharArray(buffer, mockConverter);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, fromBuffer);

        // 4. Null input should yield null output.
        assertNull("Null input must produce null output",
                CharBufferConversions.toCharArray(null, mockConverter));

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
