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

        // 1. Convert a String (CharSequence) to a char array.
        String str = "Hello";
        char[] fromString = CharBufferConversions.toCharArray(str, mockConverter);
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, fromString);

        // 2. Pass an existing char[] – the method should return the same instance.
        char[] source = new char[]{'a', 'b', 'c'};
        char[] fromCharArray = CharBufferConversions.toCharArray(source, mockConverter);
        assertSame("Should return the original char[] instance", source, fromCharArray);

        // 3. Convert a java.nio.CharBuffer to a char array.
        CharBuffer buffer = CharBuffer.wrap(new char[]{'x', 'y', 'z'});
        char[] fromBuffer = CharBufferConversions.toCharArray(buffer, mockConverter);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, fromBuffer);

        // 4. Null input should yield null output.
        assertNull("Null input must produce null output", CharBufferConversions.toCharArray(null, mockConverter));

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
