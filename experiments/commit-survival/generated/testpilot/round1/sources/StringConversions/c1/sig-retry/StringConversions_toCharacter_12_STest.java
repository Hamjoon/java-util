package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharacter(Object, Converter)}.
 */
public class StringConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // 1. Null input should return null (no conversion needed)
        assertNull("Null source should produce null", StringConversions.toCharacter(null, null));

        // 2. Input already a Character should be returned unchanged
        Character original = 'Z';
        assertEquals("Character input should be returned unchanged",
                (Object) original,
                (Object) StringConversions.toCharacter(original, null));

        // 3. Single‑character String should be converted to that character
        assertEquals("String \"A\" should convert to character 'A'",
                (Object) Character.valueOf('A'),
                (Object) StringConversions.toCharacter("A", null));

        // 4. Multi‑character String should yield the first character
        assertEquals("String \"Hello\" should convert to character 'H'",
                (Object) Character.valueOf('H'),
                (Object) StringConversions.toCharacter("Hello", null));

        // 5. Non‑String / non‑Character input should be delegated to the supplied Converter.
        //    The mock Converter will return a String, from which the first character is taken.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(String.class)))
               .thenReturn("X");
        assertEquals("Converter‑provided String \"X\" should yield character 'X'",
                (Object) Character.valueOf('X'),
                (Object) StringConversions.toCharacter(123, mockConverter));

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(123), Mockito.eq(String.class));
    }
}
