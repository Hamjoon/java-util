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
        // direct Boolean values
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String representations (case‑insensitive)
        AtomicBoolean abStrTrue = CharacterConversions.toAtomicBoolean("true", null);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        AtomicBoolean abStrFalse = CharacterConversions.toAtomicBoolean("false", null);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // Numeric values – non‑zero is true, zero is false
        AtomicBoolean abNumOne = CharacterConversions.toAtomicBoolean(1, null);
        assertNotNull(abNumOne);
        assertTrue(abNumOne.get());

        AtomicBoolean abNumZero = CharacterConversions.toAtomicBoolean(0, null);
        assertNotNull(abNumZero);
        assertFalse(abNumZero.get());

        // Custom object conversion via a supplied Converter
        class Custom {}
        Custom custom = new Custom();
        Converter converter = Mockito.mock(Converter.class);
        // When the converter is asked to convert the custom object to Boolean, return true
        Mockito.when(converter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);
        AtomicBoolean abCustom = CharacterConversions.toAtomicBoolean(custom, converter);
        assertNotNull(abCustom);
        assertTrue(abCustom.get());

        // Null input should yield null result
        assertNull(CharacterConversions.toAtomicBoolean(null, null));
    }
}
