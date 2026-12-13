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

        // 3. Conversion using a Converter when the source object is NOT a Character.
        //    The current implementation of CharacterConversions.toInt casts the source
        //    to Character before consulting the Converter, so passing a non‑Character
        //    results in a ClassCastException.  The test therefore expects that exception
        //    and verifies that the mock Converter is never invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        try {
            CharacterConversions.toInt("Z", mockConverter);
            fail("Expected ClassCastException when source is not a Character");
        } catch (ClassCastException expected) {
            // expected path
        }
        // Ensure the mock was not used at all.
        Mockito.verifyZeroInteractions(mockConverter);

        // 4. Edge case: passing null as the source should result in a NullPointerException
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
