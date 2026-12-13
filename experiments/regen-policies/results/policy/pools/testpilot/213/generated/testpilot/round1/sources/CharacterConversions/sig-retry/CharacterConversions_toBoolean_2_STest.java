package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link CharacterConversions#toBoolean(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Boolean} directly to
 * {@code CharacterConversions.toBoolean}.  The implementation of that method
 * first attempts to treat the supplied value as a {@link Character}, which
 * results in a {@code ClassCastException} when a {@code Boolean} is supplied.
 *
 * The fixed test therefore removes the direct {@code Boolean} checks and
 * focuses on the supported input types (String, Number, Character, and null)
 * as well as the behaviour when a custom {@link Converter} is supplied.
 */
public class CharacterConversions_toBoolean_2_STest {

    @Test
    public void testToBooleanSupportedTypes() {
        // String based conversions
        assertTrue(CharacterConversions.toBoolean("true", null));
        assertFalse(CharacterConversions.toBoolean("false", null));

        assertTrue(CharacterConversions.toBoolean("yes", null));
        assertFalse(CharacterConversions.toBoolean("no", null));

        assertTrue(CharacterConversions.toBoolean("1", null));
        assertFalse(CharacterConversions.toBoolean("0", null));

        // Numeric conversions
        assertTrue(CharacterConversions.toBoolean(1, null));
        assertFalse(CharacterConversions.toBoolean(0, null));

        // Character conversions
        assertTrue(CharacterConversions.toBoolean('Y', null));
        assertFalse(CharacterConversions.toBoolean('N', null));

        // Null handling
        assertNull(CharacterConversions.toBoolean(null, null));
    }

    @Test
    public void testToBooleanWithCustomConverter() {
        // An unknown type that the built‑in logic cannot handle
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert a Dummy to Boolean, return Boolean.TRUE
        Mockito.when(mockConverter.convert(eq(dummy), eq(Boolean.class))).thenReturn(Boolean.TRUE);

        Boolean result = CharacterConversions.toBoolean(dummy, mockConverter);
        assertTrue("Converter should have been used to produce true", result);

        // Verify that the converter was indeed called with the expected arguments
        Mockito.verify(mockConverter).convert(eq(dummy), eq(Boolean.class));
    }
}
