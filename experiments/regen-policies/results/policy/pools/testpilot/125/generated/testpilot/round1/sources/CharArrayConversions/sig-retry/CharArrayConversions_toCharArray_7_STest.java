package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toCharArray_7_STest {

    @Test
    public void testToCharArray() {
        // null input should return null (no conversion possible)
        assertNull(CharArrayConversions.toCharArray(null, null));

        // char[] input should be returned unchanged (same reference)
        char[] original = new char[]{'x', 'y'};
        char[] same = CharArrayConversions.toCharArray(original, null);
        assertSame("char[] should be returned unchanged", original, same);

        // String input should be converted to a char[]
        char[] fromString = CharArrayConversions.toCharArray("hello", null);
        assertArrayEquals("String should be converted to char[]",
                new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // Integer[] input should be converted using the supplied Converter
        Integer[] numbers = new Integer[]{65, 66, 67}; // ASCII for A, B, C
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(65), eq(Character.class))).thenReturn('A');
        when(mockConverter.convert(eq(66), eq(Character.class))).thenReturn('B');
        when(mockConverter.convert(eq(67), eq(Character.class))).thenReturn('C');

        char[] fromArray = CharArrayConversions.toCharArray(numbers, mockConverter);
        assertArrayEquals("Integer[] should be converted to char[] via Converter",
                new char[]{'A', 'B', 'C'}, fromArray);

        // Verify that the converter was invoked exactly three times, once per element
        verify(mockConverter, times(3)).convert(any(), eq(Character.class));
    }
}
