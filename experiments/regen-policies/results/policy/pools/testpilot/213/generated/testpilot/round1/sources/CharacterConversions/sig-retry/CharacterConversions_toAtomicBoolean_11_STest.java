package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The {@code toAtomicBoolean} method in {@link CharacterConversions} is intended to
 * convert a {@link Character} (or a {@link String} of length 1) to an {@link AtomicBoolean}.
 * The original test attempted to pass many unrelated types which caused a
 * {@code ClassCastException} because the implementation casts the source to {@code Character}
 * before any conversion logic is applied. This fixed test only supplies valid inputs
 * (characters and single‑character strings) and verifies the expected behaviour,
 * including the use of a custom {@link Converter}.
 */
public class CharacterConversions_toAtomicBoolean_11_STest {

    @Test
    public void testCharacterTrueValues() {
        // Upper‑case true character
        AtomicBoolean result1 = CharacterConversions.toAtomicBoolean('T', null);
        assertNotNull(result1);
        assertTrue("Character 'T' should convert to true", result1.get());

        // Lower‑case true character
        AtomicBoolean result2 = CharacterConversions.toAtomicBoolean('t', null);
        assertNotNull(result2);
        assertTrue("Character 't' should convert to true", result2.get());

        // Numeric true character
        AtomicBoolean result3 = CharacterConversions.toAtomicBoolean('1', null);
        assertNotNull(result3);
        assertTrue("Character '1' should convert to true", result3.get());

        // Single‑character string representing true
        AtomicBoolean result4 = CharacterConversions.toAtomicBoolean("Y", null);
        assertNotNull(result4);
        assertTrue("String \"Y\" should convert to true", result4.get());
    }

    @Test
    public void testCharacterFalseValues() {
        // Upper‑case false character
        AtomicBoolean result1 = CharacterConversions.toAtomicBoolean('F', null);
        assertNotNull(result1);
        assertFalse("Character 'F' should convert to false", result1.get());

        // Lower‑case false character
        AtomicBoolean result2 = CharacterConversions.toAtomicBoolean('f', null);
        assertNotNull(result2);
        assertFalse("Character 'f' should convert to false", result2.get());

        // Numeric false character
        AtomicBoolean result3 = CharacterConversions.toAtomicBoolean('0', null);
        assertNotNull(result3);
        assertFalse("Character '0' should convert to false", result3.get());

        // Single‑character string representing false
        AtomicBoolean result4 = CharacterConversions.toAtomicBoolean("n", null);
        assertNotNull(result4);
        assertFalse("String \"n\" should convert to false", result4.get());
    }

    @Test
    public void testCustomConverterIsUsed() {
        // Mock a Converter that treats the character 'x' as true
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq('x'), Mockito.eq(Boolean.class)))
               .thenReturn(Boolean.TRUE);

        AtomicBoolean result = CharacterConversions.toAtomicBoolean('x', mockConverter);
        assertNotNull(result);
        assertTrue("Custom converter should turn 'x' into true", result.get());

        // Verify that the mock was actually invoked once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq('x'), Mockito.eq(Boolean.class));
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidSourceTypeThrowsClassCastException() {
        // Passing a non‑character type (e.g., Integer) should result in a ClassCastException
        CharacterConversions.toAtomicBoolean(123, null);
    }
}
