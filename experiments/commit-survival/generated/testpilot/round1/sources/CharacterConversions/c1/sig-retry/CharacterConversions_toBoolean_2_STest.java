package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toBoolean(Object, Converter)}.
 */
public class CharacterConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean() {
        // direct Boolean values
        assertTrue(CharacterConversions.toBoolean(Boolean.TRUE, null));
        assertFalse(CharacterConversions.toBoolean(Boolean.FALSE, null));

        // String values (case‑insensitive, common truthy/falsy literals)
        assertTrue(CharacterConversions.toBoolean("true", null));
        assertTrue(CharacterConversions.toBoolean("TRUE", null));
        assertTrue(CharacterConversions.toBoolean("yes", null));
        assertTrue(CharacterConversions.toBoolean("YES", null));
        assertTrue(CharacterConversions.toBoolean("1", null));
        assertFalse(CharacterConversions.toBoolean("false", null));
        assertFalse(CharacterConversions.toBoolean("FALSE", null));
        assertFalse(CharacterConversions.toBoolean("no", null));
        assertFalse(CharacterConversions.toBoolean("NO", null));
        assertFalse(CharacterConversions.toBoolean("0", null));

        // Character values
        assertTrue(CharacterConversions.toBoolean('Y', null));
        assertTrue(CharacterConversions.toBoolean('y', null));
        assertTrue(CharacterConversions.toBoolean('1', null));
        assertFalse(CharacterConversions.toBoolean('N', null));
        assertFalse(CharacterConversions.toBoolean('n', null));
        assertFalse(CharacterConversions.toBoolean('0', null));

        // Numeric values
        assertTrue(CharacterConversions.toBoolean(Integer.valueOf(1), null));
        assertFalse(CharacterConversions.toBoolean(Integer.valueOf(0), null));
        assertTrue(CharacterConversions.toBoolean(Long.valueOf(1L), null));
        assertFalse(CharacterConversions.toBoolean(Long.valueOf(0L), null));

        // Delegation to a Converter for an unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        Object custom = new Object();

        // The Converter API expects (source, targetClass)
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        assertTrue(CharacterConversions.toBoolean(custom, mockConverter));
        Mockito.verify(mockConverter).convert(custom, Boolean.class);
    }
}
