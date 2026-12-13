package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link CharacterConversions#toBoolean(Object, Converter)}.
 */
public class CharacterConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean() {
        // Direct conversions without a Converter
        assertTrue(CharacterConversions.toBoolean(Boolean.TRUE, null));
        assertFalse(CharacterConversions.toBoolean(Boolean.FALSE, null));

        assertTrue(CharacterConversions.toBoolean("true", null));
        assertFalse(CharacterConversions.toBoolean("false", null));

        assertTrue(CharacterConversions.toBoolean("yes", null));
        assertFalse(CharacterConversions.toBoolean("no", null));

        assertTrue(CharacterConversions.toBoolean("1", null));
        assertFalse(CharacterConversions.toBoolean("0", null));

        assertTrue(CharacterConversions.toBoolean(1, null));
        assertFalse(CharacterConversions.toBoolean(0, null));

        assertTrue(CharacterConversions.toBoolean('Y', null));
        assertFalse(CharacterConversions.toBoolean('N', null));

        assertNull(CharacterConversions.toBoolean(null, null));

        // Conversion via a supplied Converter for an unknown type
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
