package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toCharArray_39_STest {

    @Test
    public void testToCharArray() {
        // 1. Convert a String – should produce a char[] with the same characters
        char[] resultFromString = StringConversions.toCharArray("hello", null);
        assertArrayEquals(new char[]{'h','e','l','l','o'}, resultFromString);

        // 2. Pass a char[] – should return the same array (or an equal copy)
        char[] original = new char[]{'a', 'b', 'c'};
        char[] resultFromCharArray = StringConversions.toCharArray(original, null);
        // The method is documented to return the original array when possible,
        // but at minimum it must be equal in content.
        assertArrayEquals(original, resultFromCharArray);
        // Ensure it is the same instance (the implementation returns the original)
        assertSame(original, resultFromCharArray);

        // 3. Null input – should return null
        assertNull(StringConversions.toCharArray(null, null));

        // 4. An object that is not directly convertible – the supplied Converter should be used
        Converter mockConverter = mock(Converter.class);
        Integer source = 12345;
        char[] converted = new char[]{'1','2','3','4','5'};
        when(mockConverter.convert(source, char[].class)).thenReturn(converted);

        char[] resultFromConverter = StringConversions.toCharArray(source, mockConverter);
        assertArrayEquals(converted, resultFromConverter);
        // Verify that the mock was actually invoked
        verify(mockConverter, times(1)).convert(source, char[].class);
    }
}
