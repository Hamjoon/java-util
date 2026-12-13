package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed {@link Boolean} and {@link String} values to
 * {@code CharacterConversions.toAtomicBoolean}.  The implementation of
 * {@code toAtomicBoolean} expects a {@link Character} (or a value that can be
 * converted to a {@code Character}) and therefore threw a
 * {@code ClassCastException}.  This fixed test supplies appropriate
 * {@code Character} inputs and verifies the conversion logic, including a
 * mocked {@link Converter} scenario.
 */
public class CharacterConversions_toAtomicBoolean_11_SBTest {

    @Test
    public void testToAtomicBoolean_withDirectCharacters() {
        // 1. Direct Character input representing true
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        // 2. Direct Character input representing false
        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('f', null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // 3. Upper‑case characters should also be handled
        AtomicBoolean abUpperTrue = CharacterConversions.toAtomicBoolean('Y', null);
        assertNotNull(abUpperTrue);
        assertTrue(abUpperTrue.get());

        AtomicBoolean abUpperFalse = CharacterConversions.toAtomicBoolean('N', null);
        assertNotNull(abUpperFalse);
        assertFalse(abUpperFalse.get());

        // 4. Numeric characters – '1' is true, '0' is false (as per the library's rules)
        AtomicBoolean abOne = CharacterConversions.toAtomicBoolean('1', null);
        assertNotNull(abOne);
        assertTrue(abOne.get());

        AtomicBoolean abZero = CharacterConversions.toAtomicBoolean('0', null);
        assertNotNull(abZero);
        assertFalse(abZero.get());
    }

    @Test
    public void testToAtomicBoolean_withMockedConverter() {
        // The mock will be asked to convert the character 'y' to a Boolean and will return Boolean.TRUE.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert('y', Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromMock = CharacterConversions.toAtomicBoolean('y', mockConverter);
        assertNotNull(abFromMock);
        assertTrue(abFromMock.get());

        // Verify that the mock was indeed invoked with the expected arguments.
        Mockito.verify(mockConverter).convert('y', Boolean.class);
    }
}
