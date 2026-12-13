package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CharArrayConversions#toCharArray(Object, Converter)}.
 */
public class CharArrayConversions_toCharArray_7_STest {

    @Test
    public void testToCharArray() {
        // 1. Passing a char[] should return the same instance (no conversion).
        char[] original = new char[]{'x', 'y'};
        assertSame("char[] should be returned unchanged", original,
                CharArrayConversions.toCharArray(original, null));

        // 2. Passing a String should be converted via String#toCharArray().
        char[] fromString = CharArrayConversions.toCharArray("hello", null);
        assertArrayEquals("String should be converted to char[]",
                new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // 3. Passing a Collection should use the supplied Converter to turn each element
        //    into a Character and then build a char[].
        List<String> list = Arrays.asList("a", "b", "c");
        Converter mockConverter = Mockito.mock(Converter.class);
        // Convert any String element to its first character.
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(Character.class)))
                .thenAnswer(invocation -> {
                    String s = invocation.getArgument(0);
                    return s.charAt(0);
                });

        char[] fromCollection = CharArrayConversions.toCharArray(list, mockConverter);
        assertArrayEquals("Collection elements should be converted to char[] via Converter",
                new char[]{'a', 'b', 'c'}, fromCollection);
    }
}
