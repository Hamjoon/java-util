package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toInt(Object, Converter)}.
 */
public class CharacterConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // 1. Direct conversion from a Character instance – should return the Unicode code point.
        int fromChar = CharacterConversions.toInt('A', null);
        assertEquals((int) 'A', fromChar);

        // 2. Direct conversion from a primitive char (autoboxed to Character) – same result.
        int fromPrimitiveChar = CharacterConversions.toInt((Object) 'B', null);
        assertEquals((int) 'B', fromPrimitiveChar);

        // 3. Conversion using a Converter when the source object is not a Character.
        //    We mock a Converter that knows how to turn a String into a Character.
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the String "Z" to a Character, return the Character 'Z'.
        Mockito.when(mockConverter.convert(Mockito.eq("Z"), Mockito.eq(Character.class)))
               .thenReturn('Z');

        int fromStringViaConverter = CharacterConversions.toInt("Z", mockConverter);
        assertEquals((int) 'Z', fromStringViaConverter);

        // 4. Verify that the mock Converter was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert(Mockito.eq("Z"), Mockito.eq(Character.class));

        // 5. Edge case: passing null as the source should result in a NullPointerException
        //    (the actual implementation throws NPE for null input). Adjust the expectation
        //    if the real method behaves differently.
        try {
            CharacterConversions.toInt(null, null);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
