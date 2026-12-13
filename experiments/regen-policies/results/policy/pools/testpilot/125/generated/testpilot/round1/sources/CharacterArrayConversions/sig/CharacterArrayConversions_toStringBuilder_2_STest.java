package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuilder_2_STest {

    @Test
    public void testToStringBuilder() {
        // 1. char[] input – should produce a StringBuilder with the same characters
        char[] primitiveChars = {'h', 'e', 'l', 'l', 'o'};
        StringBuilder sbFromPrimitive = CharacterArrayConversions.toStringBuilder(primitiveChars, null);
        assertNotNull("Result must not be null for a non‑null char[]", sbFromPrimitive);
        assertEquals("hello", sbFromPrimitive.toString());

        // 2. Character[] input – should produce a StringBuilder with the same characters
        Character[] objectChars = {'J', 'U', 'N', 'I', 'T'};
        StringBuilder sbFromObject = CharacterArrayConversions.toStringBuilder(objectChars, null);
        assertNotNull("Result must not be null for a non‑null Character[]", sbFromObject);
        assertEquals("JUNIT", sbFromObject.toString());

        // 3. Fallback conversion – when the source is not a char[]/Character[],
        //    the supplied Converter should be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer source = 123;
        StringBuilder expectedBuilder = new StringBuilder("123");
        Mockito.when(mockConverter.convert(source, StringBuilder.class)).thenReturn(expectedBuilder);

        StringBuilder sbFromFallback = CharacterArrayConversions.toStringBuilder(source, mockConverter);
        assertSame("The fallback conversion should return the exact instance supplied by the mock",
                expectedBuilder, sbFromFallback);
        Mockito.verify(mockConverter).convert(source, StringBuilder.class);
    }
}
