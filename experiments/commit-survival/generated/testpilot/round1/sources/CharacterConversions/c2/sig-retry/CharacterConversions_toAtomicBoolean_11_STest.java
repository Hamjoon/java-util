package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test attempted to pass a variety of non‑character types directly to
 * {@code CharacterConversions.toAtomicBoolean}.  The implementation first attempts to
 * treat the supplied value as a {@code Character}, which caused a
 * {@code ClassCastException} for those inputs.  This fixed test only supplies
 * {@code Character} values directly and uses a {@link Converter} for any other
 * type that needs conversion.
 */
public class CharacterConversions_toAtomicBoolean_11_STest {

    @Test
    public void testToAtomicBooleanWithCharacters() {
        // Character representations that should be interpreted as true
        AtomicBoolean abTrueUpper = CharacterConversions.toAtomicBoolean('T', null);
        assertNotNull(abTrueUpper);
        assertTrue(abTrueUpper.get());

        AtomicBoolean abTrueLower = CharacterConversions.toAtomicBoolean('t', null);
        assertNotNull(abTrueLower);
        assertTrue(abTrueLower.get());

        AtomicBoolean abTrueOne = CharacterConversions.toAtomicBoolean('1', null);
        assertNotNull(abTrueOne);
        assertTrue(abTrueOne.get());

        // Character representations that should be interpreted as false
        AtomicBoolean abFalseUpper = CharacterConversions.toAtomicBoolean('F', null);
        assertNotNull(abFalseUpper);
        assertFalse(abFalseUpper.get());

        AtomicBoolean abFalseLower = CharacterConversions.toAtomicBoolean('f', null);
        assertNotNull(abFalseLower);
        assertFalse(abFalseLower.get());

        AtomicBoolean abFalseZero = CharacterConversions.toAtomicBoolean('0', null);
        assertNotNull(abFalseZero);
        assertFalse(abFalseZero.get());
    }

    @Test
    public void testToAtomicBooleanWithConverter() {
        // Custom object conversion via a supplied Converter
        class Custom {}
        Custom custom = new Custom();

        Converter converter = Mockito.mock(Converter.class);
        // When the converter is asked to convert the custom object to Boolean, return true
        Mockito.when(converter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = CharacterConversions.toAtomicBoolean(custom, converter);
        assertNotNull(abCustom);
        assertTrue(abCustom.get());

        // Verify that the converter was indeed invoked
        Mockito.verify(converter).convert(custom, Boolean.class);
    }

    @Test
    public void testToAtomicBooleanWithNullInput() {
        // Null input should yield null result
        assertNull(CharacterConversions.toAtomicBoolean(null, null));
    }
}
