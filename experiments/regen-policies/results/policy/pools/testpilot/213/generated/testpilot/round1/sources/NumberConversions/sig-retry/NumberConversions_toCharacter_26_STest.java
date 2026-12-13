package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toCharacter(Object, Converter)}.
 */
public class NumberConversions_toCharacter_26_STest {

    @Test
    public void testToCharacter() {
        // 1. Direct conversion from a Number (int) – expects the Unicode character with that code point.
        Integer intVal = 65; // Unicode for 'A'
        char fromInt = NumberConversions.toCharacter(intVal, null);
        assertEquals('A', fromInt);

        // 2. Direct conversion from a Character – should return the same character.
        Character charVal = 'x';
        char fromChar = NumberConversions.toCharacter(charVal, null);
        assertEquals('x', fromChar);

        // 3. Conversion from a String via a supplied Converter – expects the first character of the string.
        String strVal = "Zebra";
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(strVal, Character.class)).thenReturn('Z');

        char fromString = NumberConversions.toCharacter(strVal, stringConverter);
        assertEquals('Z', fromString);
        Mockito.verify(stringConverter, Mockito.times(1)).convert(strVal, Character.class);

        // 4. When the source object is not a recognised type, the supplied Converter should be used.
        Object unknown = new Object(); // not a Number, String or Character
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Character.class)).thenReturn('Q');

        char fromConverter = NumberConversions.toCharacter(unknown, mockConverter);
        assertEquals('Q', fromConverter);
        // Verify that the mock was indeed invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Character.class);
    }
}
