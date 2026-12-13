package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed non‑character values (Boolean, String, Number) with a {@code null}
 * {@link Converter}.  {@code CharacterConversions.toAtomicBoolean} expects a {@link Character}
 * when no {@code Converter} is supplied, and therefore attempted to cast those values to
 * {@code Character}, resulting in a {@code ClassCastException}.  This fixed test supplies only
 * {@code Character} inputs (or a mock {@code Converter} for non‑character types) and verifies
 * the expected behaviour.
 */
public class CharacterConversions_toAtomicBoolean_11_SBTest {

    // Simple custom type used to verify that a supplied Converter is consulted.
    private static class MyCustom {
        private final boolean value;
        MyCustom(boolean value) { this.value = value; }
        boolean getValue() { return value; }
    }

    @Test
    public void testToAtomicBoolean_withCharacters() {
        // 1. Characters that should map to true
        AtomicBoolean abTrue1 = CharacterConversions.toAtomicBoolean('t', null);
        assertTrue("AtomicBoolean should be true for character 't'", abTrue1.get());

        AtomicBoolean abTrue2 = CharacterConversions.toAtomicBoolean('Y', null);
        assertTrue("AtomicBoolean should be true for character 'Y'", abTrue2.get());

        AtomicBoolean abTrue3 = CharacterConversions.toAtomicBoolean('1', null);
        assertTrue("AtomicBoolean should be true for character '1'", abTrue3.get());

        // 2. Characters that should map to false
        AtomicBoolean abFalse1 = CharacterConversions.toAtomicBoolean('f', null);
        assertFalse("AtomicBoolean should be false for character 'f'", abFalse1.get());

        AtomicBoolean abFalse2 = CharacterConversions.toAtomicBoolean('N', null);
        assertFalse("AtomicBoolean should be false for character 'N'", abFalse2.get());

        AtomicBoolean abFalse3 = CharacterConversions.toAtomicBoolean('0', null);
        assertFalse("AtomicBoolean should be false for character '0'", abFalse3.get());

        // 3. Null input – expected to be false (the default for Boolean conversion)
        AtomicBoolean abNull = CharacterConversions.toAtomicBoolean(null, null);
        assertFalse("AtomicBoolean should be false for null input", abNull.get());

        // 4. Verify that each call returns a distinct AtomicBoolean instance
        assertNotSame("Each conversion should produce a new AtomicBoolean instance", abTrue1, abTrue2);
        assertNotSame(abTrue1, abTrue3);
        assertNotSame(abTrue1, abFalse1);
        assertNotSame(abTrue1, abNull);
    }

    @Test
    public void testToAtomicBoolean_withCustomConverter() {
        // 5. Conversion using a supplied Converter (mocked) for a non‑character type
        MyCustom custom = new MyCustom(true);
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning MyCustom into Boolean.TRUE
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = CharacterConversions.toAtomicBoolean(custom, mockConverter);
        assertTrue("AtomicBoolean should reflect the value supplied by the mock Converter", abCustom.get());

        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter).convert(custom, Boolean.class);
    }
}
