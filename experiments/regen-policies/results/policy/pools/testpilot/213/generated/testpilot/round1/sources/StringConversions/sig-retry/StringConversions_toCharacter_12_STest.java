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
        // 1. Direct Character instance – should be returned unchanged.
        assertEquals('c', StringConversions.toCharacter('c', null));

        // 2. Single‑character String – the first (and only) char should be returned.
        assertEquals('x', StringConversions.toCharacter("x", null));

        // 3. Null source – the method is defined to return the null‑character.
        assertEquals('\0', StringConversions.toCharacter(null, null));

        // 4. Non‑String / non‑Character source – the supplied Converter must be used.
        //    We mock a Converter that converts the Integer 123 to the String "A".
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.<String>when(mockConverter.convert(123, String.class)).thenReturn("A");

        char result = StringConversions.toCharacter(123, mockConverter);
        assertEquals('A', result);

        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert(123, String.class);
    }
}
