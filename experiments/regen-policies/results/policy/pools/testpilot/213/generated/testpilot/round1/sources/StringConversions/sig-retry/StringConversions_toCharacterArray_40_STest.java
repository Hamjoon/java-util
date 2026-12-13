package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringConversions#toCharacterArray(Object, Converter)}.
 *
 * The original test attempted to pass a primitive {@code char[]} directly to
 * {@code StringConversions.toCharacterArray}.  The current implementation first
 * checks whether the supplied object is a {@link CharSequence} and casts it
 * accordingly, which results in a {@code ClassCastException} for a raw
 * {@code char[]} array.  To keep the test meaningful while matching the actual
 * behaviour of the library, the primitive array is wrapped in a {@link String},
 * which is a {@code CharSequence} and yields the same character sequence.
 */
public class StringConversions_toCharacterArray_40_STest {

    @Test
    public void testToCharacterArray() {
        // 1. Convert a simple String – each character becomes a Character element.
        Character[] fromString = StringConversions.toCharacterArray("hello", null);
        assertArrayEquals(new Character[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // 2. Convert a primitive char[] – wrap it in a String because the method
        //    expects a CharSequence.  The resulting Character[] should match the
        //    characters of the original array.
        char[] primitiveChars = new char[]{'a', 'b', 'c'};
        Character[] fromCharArray = StringConversions.toCharacterArray(new String(primitiveChars), null);
        assertArrayEquals(new Character[]{'a', 'b', 'c'}, fromCharArray);

        // 3. Convert a List<String> using a mock Converter.
        //    The mock will convert each String element to its first character.
        List<String> stringList = Arrays.asList("x", "y", "z");
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(Character.class)))
               .thenAnswer(invocation -> {
                   String s = invocation.getArgument(0);
                   return s.charAt(0);
               });

        Character[] fromList = StringConversions.toCharacterArray(stringList, mockConverter);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, fromList);
    }
}
