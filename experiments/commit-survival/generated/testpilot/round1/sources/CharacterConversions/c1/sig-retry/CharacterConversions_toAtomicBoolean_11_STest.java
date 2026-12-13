package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 */
public class CharacterConversions_toAtomicBoolean_11_STest {

    @Test
    public void testToAtomicBoolean() {
        // null input should return null (no conversion possible)
        assertNull(CharacterConversions.toAtomicBoolean(null, null));

        // Direct Boolean values
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String representations (case‑insensitive)
        AtomicBoolean fromStringTrue = CharacterConversions.toAtomicBoolean("true", null);
        assertNotNull(fromStringTrue);
        assertTrue(fromStringTrue.get());

        AtomicBoolean fromStringFalse = CharacterConversions.toAtomicBoolean("FALSE", null);
        assertNotNull(fromStringFalse);
        assertFalse(fromStringFalse.get());

        // Numeric values: 0 → false, any non‑zero → true
        AtomicBoolean fromZero = CharacterConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertNotNull(fromZero);
        assertFalse(fromZero.get());

        AtomicBoolean fromOne = CharacterConversions.toAtomicBoolean(Integer.valueOf(1), null);
        assertNotNull(fromOne);
        assertTrue(fromOne.get());

        AtomicBoolean fromMinus = CharacterConversions.toAtomicBoolean(Long.valueOf(-5L), null);
        assertNotNull(fromMinus);
        assertTrue(fromMinus.get());

        // Character values: 't'/'T' → true, 'f'/'F' → false
        AtomicBoolean fromCharT = CharacterConversions.toAtomicBoolean('t', null);
        assertNotNull(fromCharT);
        assertTrue(fromCharT.get());

        AtomicBoolean fromCharF = CharacterConversions.toAtomicBoolean('F', null);
        assertNotNull(fromCharF);
        assertFalse(fromCharF.get());

        // Verify that a non‑null Converter is *not* invoked for directly supported types
        Converter mockConverter = Mockito.mock(Converter.class);
        CharacterConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        CharacterConversions.toAtomicBoolean("true", mockConverter);
        // No interaction should have occurred because the method handles these types itself
        Mockito.verifyNoInteractions(mockConverter);
    }
}
