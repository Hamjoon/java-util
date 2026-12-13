package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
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
        // -----------------------------------------------------------------
        // 1. char[] input – should produce a StringBuilder with the same text.
        // -----------------------------------------------------------------
        char[] primitiveChars = new char[] {'a', 'b', 'c'};
        StringBuilder sbFromPrimitive = CharacterArrayConversions.toStringBuilder(primitiveChars, null);
        assertNotNull("Result must not be null for a char[] input", sbFromPrimitive);
        assertEquals("abc", sbFromPrimitive.toString());

        // -----------------------------------------------------------------
        // 2. Character[] input – the method should use the supplied Converter
        //    to convert each element (we mock it to behave as an identity
        //    conversion) and build the resulting StringBuilder.
        // -----------------------------------------------------------------
        Character[] objectChars = new Character[] {'x', 'y', 'z'};
        Converter mockConverter = Mockito.mock(Converter.class);
        // The real implementation calls converter.convert(element, Character.class);
        // We make the mock simply return the element it receives.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Character.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        StringBuilder sbFromObject = CharacterArrayConversions.toStringBuilder(objectChars, mockConverter);
        assertNotNull("Result must not be null for a Character[] input", sbFromObject);
        assertEquals("xyz", sbFromObject.toString());

        // Verify that the converter was invoked exactly once per array element.
        Mockito.verify(mockConverter, Mockito.times(3))
               .convert(Mockito.any(), Mockito.eq(Character.class));

        // -----------------------------------------------------------------
        // 3. null input – the method should return null rather than throwing.
        // -----------------------------------------------------------------
        assertNull("Null input must yield null output", CharacterArrayConversions.toStringBuilder(null, null));
    }
}
