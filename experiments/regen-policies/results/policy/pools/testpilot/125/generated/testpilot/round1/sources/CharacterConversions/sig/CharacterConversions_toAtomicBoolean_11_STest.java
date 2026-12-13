package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 */
public class CharacterConversions_toAtomicBoolean_11_STest {

    @Test
    public void testToAtomicBoolean() {
        // direct Boolean values
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String values (case‑insensitive)
        assertTrue(CharacterConversions.toAtomicBoolean("true", null).get());
        assertTrue(CharacterConversions.toAtomicBoolean("TRUE", null).get());
        assertFalse(CharacterConversions.toAtomicBoolean("false", null).get());
        assertFalse(CharacterConversions.toAtomicBoolean("FALSE", null).get());

        // Numeric values (zero = false, non‑zero = true)
        assertTrue(CharacterConversions.toAtomicBoolean(1, null).get());
        assertTrue(CharacterConversions.toAtomicBoolean(-42, null).get());
        assertFalse(CharacterConversions.toAtomicBoolean(0, null).get());

        // Character values (Y/y/T/t = true, N/n/F/f = false)
        assertTrue(CharacterConversions.toAtomicBoolean('Y', null).get());
        assertTrue(CharacterConversions.toAtomicBoolean('y', null).get());
        assertTrue(CharacterConversions.toAtomicBoolean('T', null).get());
        assertTrue(CharacterConversions.toAtomicBoolean('t', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('N', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('n', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('F', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('f', null).get());

        // Null input should return null (as per library contract)
        assertNull(CharacterConversions.toAtomicBoolean(null, null));

        // Verify that a supplied Converter is consulted
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("customValue", Boolean.class)).thenReturn(Boolean.TRUE);
        AtomicBoolean abFromConverter = CharacterConversions.toAtomicBoolean("customValue", mockConverter);
        assertNotNull(abFromConverter);
        assertTrue(abFromConverter.get());
        Mockito.verify(mockConverter).convert("customValue", Boolean.class);
    }
}
