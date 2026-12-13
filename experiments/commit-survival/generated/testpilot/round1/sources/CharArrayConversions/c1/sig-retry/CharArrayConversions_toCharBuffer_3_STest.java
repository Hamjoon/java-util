package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

public class CharArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // Create a mock Converter – it will be used only for the "unknown" case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct conversion from a char[] should produce a CharBuffer wrapping the same array.
        char[] charArray = new char[]{'a', 'b', 'c'};
        CharBuffer fromCharArray = CharArrayConversions.toCharBuffer(charArray, mockConverter);
        assertNotNull("CharBuffer from char[] must not be null", fromCharArray);
        assertEquals("CharBuffer length must match source array length", charArray.length, fromCharArray.remaining());
        assertArrayEquals("Underlying array must be the original char[]", charArray, fromCharArray.array());

        // 2. Conversion from a CharSequence (String) should yield a CharBuffer with identical content.
        // Cast to CharSequence to select the overload that handles CharSequence directly.
        String sourceString = "hello";
        CharBuffer fromString = CharArrayConversions.toCharBuffer((CharSequence) sourceString, mockConverter);
        assertNotNull("CharBuffer from String must not be null", fromString);
        assertEquals("CharBuffer content must equal the source String", sourceString, fromString.toString());

        // 3. For an object that is not directly supported, the Converter should be invoked.
        Object unknown = new Object();
        char[] convertedChars = new char[]{'x', 'y'};
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(char[].class)))
               .thenReturn(convertedChars);

        CharBuffer fromUnknown = CharArrayConversions.toCharBuffer(unknown, mockConverter);
        assertNotNull("CharBuffer from unknown object must not be null", fromUnknown);
        assertEquals("CharBuffer content must match the chars returned by the Converter", "xy", fromUnknown.toString());

        // Verify that the mock Converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, char[].class);
    }
}
