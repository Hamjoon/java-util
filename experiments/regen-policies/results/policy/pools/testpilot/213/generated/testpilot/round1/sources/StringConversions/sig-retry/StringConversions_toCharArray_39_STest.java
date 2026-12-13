package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharArray(Object, Converter)}.
 */
public class StringConversions_toCharArray_39_STest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should throw NullPointerException (current implementation behaviour)
        assertThrows("Converting null should throw NPE", NullPointerException.class,
                () -> StringConversions.toCharArray(null, converter));

        // 2. Converting a String should produce a matching char[]
        char[] fromString = StringConversions.toCharArray("hello", converter);
        assertArrayEquals("String \"hello\" should convert to char[]{'h','e','l','l','o'}",
                new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // 3. Converting an empty String should produce an empty char[]
        char[] fromEmptyString = StringConversions.toCharArray("", converter);
        assertArrayEquals("Empty string should convert to empty char array",
                new char[0], fromEmptyString);

        // 4. Converting an existing char[] should return an equal array (content)
        char[] original = new char[]{'a', 'b', 'c'};
        char[] fromCharArray = StringConversions.toCharArray(original, converter);
        assertArrayEquals("Converting a char[] should preserve its contents",
                original, fromCharArray);

        // 5. Converting a Character[] should produce a matching char[]
        Character[] characterArray = new Character[]{'x', 'y', 'z'};
        char[] fromCharacterArray = StringConversions.toCharArray(characterArray, converter);
        assertArrayEquals("Character[] should convert to equivalent char[]",
                new char[]{'x', 'y', 'z'}, fromCharacterArray);
    }
}
