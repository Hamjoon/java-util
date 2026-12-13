package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toCharacter(Object, Converter)}.
 */
public class NumberConversions_toCharacter_26_STest {

    @Test
    public void testToCharacter() {
        // 1. Direct conversion from a Number (int) – should map 65 -> 'A'
        char fromInt = NumberConversions.toCharacter(65, null);
        assertEquals('A', fromInt);

        // 2. Direct conversion from a Number (long) – should map 98L -> 'b'
        char fromLong = NumberConversions.toCharacter(98L, null);
        assertEquals('b', fromLong);

        // 3. Direct conversion from a Number (double) – should map 67.0 -> 'C'
        char fromDouble = NumberConversions.toCharacter(67.0, null);
        assertEquals('C', fromDouble);

        // 4. Conversion from a String containing a single character – should return that character
        char fromString = NumberConversions.toCharacter("d", null);
        assertEquals('d', fromString);

        // 5. Conversion from a Character – should return the same character
        char fromChar = NumberConversions.toCharacter('e', null);
        assertEquals('e', fromChar);

        // 6. Null input – the implementation returns the null‑character (U+0000)
        char fromNull = NumberConversions.toCharacter(null, null);
        assertEquals('\0', fromNull);

        // 7. Use a mocked Converter for a custom type.
        //    The mock is set up to return the String "Z" when asked to convert the custom object.
        class CustomObj {}
        CustomObj custom = new CustomObj();

        Converter mockConverter = Mockito.mock(Converter.class);
        // The NumberConversions implementation will ask the converter to produce a String.
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(String.class)))
               .thenReturn("Z");

        char fromCustom = NumberConversions.toCharacter(custom, mockConverter);
        assertEquals('Z', fromCustom);

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter).convert(custom, String.class);
    }
}
