package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // 1) char[] input – should produce a StringBuilder with the same characters
        //    and must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        char[] primitiveChars = new char[]{'J', 'u', 'n', 'i', 't'};
        Converter mockConverter1 = Mockito.mock(Converter.class);
        StringBuilder sbFromPrimitive = CharacterArrayConversions.toStringBuilder(primitiveChars, mockConverter1);
        assertNotNull("Result must not be null for char[] input", sbFromPrimitive);
        assertEquals("Junit", sbFromPrimitive.toString());
        // No interaction with the converter for primitive char[] handling
        Mockito.verifyZeroInteractions(mockConverter1);

        // -----------------------------------------------------------------
        // 2) Character[] input – same expectation as for primitive char[].
        // -----------------------------------------------------------------
        Character[] objectChars = new Character[]{'A', 'B', 'C'};
        Converter mockConverter2 = Mockito.mock(Converter.class);
        StringBuilder sbFromObject = CharacterArrayConversions.toStringBuilder(objectChars, mockConverter2);
        assertNotNull("Result must not be null for Character[] input", sbFromObject);
        assertEquals("ABC", sbFromObject.toString());
        // Still no interaction with the converter
        Mockito.verifyZeroInteractions(mockConverter2);

        // -----------------------------------------------------------------
        // 3) Non‑char input – the method should delegate to the Converter.
        // -----------------------------------------------------------------
        String nonCharInput = "fallback";
        StringBuilder expectedFromConverter = new StringBuilder("converted");
        Converter mockConverter3 = Mockito.mock(Converter.class);
        // Define the behaviour of the mock: when asked to convert the String to a StringBuilder,
        // return the pre‑created StringBuilder instance.
        Mockito.when(mockConverter3.convert(nonCharInput, StringBuilder.class))
               .thenReturn(expectedFromConverter);

        StringBuilder sbFromFallback = CharacterArrayConversions.toStringBuilder(nonCharInput, mockConverter3);
        assertSame("The returned StringBuilder must be the exact instance supplied by the Converter",
                   expectedFromConverter, sbFromFallback);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter3).convert(nonCharInput, StringBuilder.class);
    }
}
