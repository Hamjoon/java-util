package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link StringConversions#toCharacterArray(Object, Converter)}.
 */
public class StringConversions_toCharacterArray_40_STest {

    @Test
    public void testToCharacterArray() {
        // 1. Convert a simple String – converter should not be used.
        String stringInput = "hello";
        Character[] fromString = StringConversions.toCharacterArray(stringInput, null);
        assertArrayEquals(new Character[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // 2. Convert a primitive char[] – the method expects a CharSequence, so wrap the char[]
        //    in a String before calling the conversion method.
        char[] charArrayInput = new char[]{'a', 'b', 'c'};
        String wrappedCharArray = new String(charArrayInput);
        Character[] fromCharArray = StringConversions.toCharacterArray(wrappedCharArray, null);
        assertArrayEquals(new Character[]{'a', 'b', 'c'}, fromCharArray);

        // 3. Convert a List<String> – each element must be converted via the supplied Converter.
        List<String> listInput = Arrays.asList("x", "y");
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define mock behaviour: each String is converted to its first character.
        Mockito.when(mockConverter.convert("x", Character.class)).thenReturn('x');
        Mockito.when(mockConverter.convert("y", Character.class)).thenReturn('y');

        Character[] fromList = StringConversions.toCharacterArray(listInput, mockConverter);
        assertArrayEquals(new Character[]{'x', 'y'}, fromList);

        // Verify that the converter was invoked exactly once per list element.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("x", Character.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("y", Character.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
