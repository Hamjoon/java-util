package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteArrayConversions_toCharArray_4_STest {

    @Test
    public void testToCharArray() {
        // a mock Converter – the current implementation of toCharArray does not invoke it,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. null input should yield null
        assertNull(ByteArrayConversions.toCharArray(null, mockConverter));

        // 2. char[] input should be returned unchanged (or at least equal)
        char[] originalChars = new char[] {'x', 'y', 'z'};
        char[] resultFromCharArray = ByteArrayConversions.toCharArray(originalChars, mockConverter);
        assertArrayEquals(originalChars, resultFromCharArray);

        // 3. byte[] input should be converted to a char[] using the byte values as ASCII/UTF‑8 chars
        byte[] byteData = new byte[] {65, 66, 67}; // 'A', 'B', 'C'
        char[] expectedFromBytes = new char[] {'A', 'B', 'C'};
        char[] resultFromByteArray = ByteArrayConversions.toCharArray(byteData, mockConverter);
        assertArrayEquals(expectedFromBytes, resultFromByteArray);

        // 4. String input should be converted to its char[] representation
        String text = "Hello";
        char[] expectedFromString = text.toCharArray();
        char[] resultFromString = ByteArrayConversions.toCharArray(text, mockConverter);
        assertArrayEquals(expectedFromString, resultFromString);
    }
}
