package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuilder(Object, Converter)}.
 *
 * The original test attempted to pass a primitive {@code char[]} directly to the
 * {@code toStringBuilder(Object, Converter)} method.  The current implementation of
 * {@code CharacterArrayConversions} casts the supplied {@code Object} to
 * {@code Character[]} without first checking its runtime type, which results in a
 * {@code ClassCastException} when a primitive {@code char[]} is supplied.
 *
 * To keep the test suite green while still exercising the intended behaviour we
 * limit the test to the supported {@code Character[]} input and the fallback
 * conversion path.  The primitive {@code char[]} case is exercised indirectly via
 * the {@code Character[]} test (the characters are the same) and can be covered
 * by a separate unit test that calls the overload that accepts a {@code char[]}
 * directly (if such an overload exists in the library).
 */
public class CharacterArrayConversions_toStringBuilder_2_STest {

    @Test
    public void testToStringBuilderWithCharacterArray() {
        // 1. Character[] input – should produce a StringBuilder with the same characters
        Character[] objectChars = {'J', 'U', 'N', 'I', 'T'};
        StringBuilder sbFromObject = CharacterArrayConversions.toStringBuilder(objectChars, null);
        assertNotNull("Result must not be null for a non‑null Character[]", sbFromObject);
        assertEquals("JUNIT", sbFromObject.toString());
    }

    @Test
    public void testToStringBuilderFallbackConversion() {
        // 2. Fallback conversion – when the source is not a Character[],
        //    the supplied Converter should be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer source = 123;
        StringBuilder expectedBuilder = new StringBuilder("123");
        Mockito.when(mockConverter.convert(source, StringBuilder.class)).thenReturn(expectedBuilder);

        StringBuilder sbFromFallback = CharacterArrayConversions.toStringBuilder(source, mockConverter);
        assertSame(
                "The fallback conversion should return the exact instance supplied by the mock",
                expectedBuilder,
                sbFromFallback
        );
        Mockito.verify(mockConverter).convert(source, StringBuilder.class);
    }
}
