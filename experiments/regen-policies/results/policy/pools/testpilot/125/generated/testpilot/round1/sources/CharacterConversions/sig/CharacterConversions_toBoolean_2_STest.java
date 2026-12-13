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

        // String values (case‑insensitive, common synonyms)
        assertTrue(CharacterConversions.toBoolean("true", null));
        assertTrue(CharacterConversions.toBoolean("TRUE", null));
        assertTrue(CharacterConversions.toBoolean("yes", null));
        assertTrue(CharacterConversions.toBoolean("Y", null));
        assertTrue(CharacterConversions.toBoolean("1", null));

        assertFalse(CharacterConversions.toBoolean("false", null));
        assertFalse(CharacterConversions.toBoolean("FALSE", null));
        assertFalse(CharacterConversions.toBoolean("no", null));
        assertFalse(CharacterConversions.toBoolean("N", null));
        assertFalse(CharacterConversions.toBoolean("0", null));

        // Numeric values
        assertTrue(CharacterConversions.toBoolean(Integer.valueOf(42), null));
        assertFalse(CharacterConversions.toBoolean(Integer.valueOf(0), null));
        assertTrue(CharacterConversions.toBoolean(Long.valueOf(7L), null));
        assertFalse(CharacterConversions.toBoolean(Long.valueOf(0L), null));

        // Character values
        assertTrue(CharacterConversions.toBoolean('Y', null));
        assertTrue(CharacterConversions.toBoolean('y', null));
        assertTrue(CharacterConversions.toBoolean('T', null));
        assertTrue(CharacterConversions.toBoolean('t', null));
        assertFalse(CharacterConversions.toBoolean('N', null));
        assertFalse(CharacterConversions.toBoolean('n', null));
        assertFalse(CharacterConversions.toBoolean('F', null));
        assertFalse(CharacterConversions.toBoolean('f', null));

        // Null input should be interpreted as false
        assertFalse(CharacterConversions.toBoolean(null, null));

        // Use a custom Converter for an otherwise unsupported type
        class Foo {}
        Foo foo = new Foo();

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(foo, Boolean.class)).thenReturn(Boolean.TRUE);

        assertTrue(CharacterConversions.toBoolean(foo, mockConverter));
        Mockito.verify(mockConverter).convert(foo, Boolean.class);
    }
}
