package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class CharacterConversions_toBoolean_2_STest {

    @Test
    public void testToBooleanSupportedTypes() {
        // Direct conversions without a Converter for supported types
        assertTrue(CharacterConversions.toBoolean('Y', null));
        assertFalse(CharacterConversions.toBoolean('N', null));
        assertTrue(CharacterConversions.toBoolean('y', null));
        assertFalse(CharacterConversions.toBoolean('n', null));

        assertTrue(CharacterConversions.toBoolean('1', null));
        assertFalse(CharacterConversions.toBoolean('0', null));

        assertTrue(CharacterConversions.toBoolean(1, null));
        assertFalse(CharacterConversions.toBoolean(0, null));

        // Null input should be treated as false (as per typical conversion semantics)
        assertFalse(CharacterConversions.toBoolean(null, null));
    }

    @Test
    public void testToBooleanUnsupportedStringTypes() {
        // The current implementation does not handle String inputs directly and
        // attempts to cast them to Character, resulting in a ClassCastException.
        // Verify that this exception is indeed thrown for each string case.
        try {
            CharacterConversions.toBoolean("true", null);
            fail("Expected ClassCastException for String input \"true\"");
        } catch (ClassCastException ignored) {
        }

        try {
            CharacterConversions.toBoolean("TRUE", null);
            fail("Expected ClassCastException for String input \"TRUE\"");
        } catch (ClassCastException ignored) {
        }

        try {
            CharacterConversions.toBoolean("false", null);
            fail("Expected ClassCastException for String input \"false\"");
        } catch (ClassCastException ignored) {
        }

        try {
            CharacterConversions.toBoolean("FALSE", null);
            fail("Expected ClassCastException for String input \"FALSE\"");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testToBooleanWithConverterForUnknownTypes() {
        // When the type is not directly supported, the supplied Converter should be used.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate a Converter that always returns Boolean.TRUE for any input.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class))).thenReturn(Boolean.TRUE);

        Object unknown = new Object();
        boolean converted = CharacterConversions.toBoolean(unknown, mockConverter);
        assertTrue("Converter should supply the boolean value", converted);
        // Verify that the converter was actually invoked with the unknown object.
        Mockito.verify(mockConverter).convert(unknown, Boolean.class);
    }
}
