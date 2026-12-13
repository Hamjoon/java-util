package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The {@code CharacterConversions.toAtomicBoolean} method is designed to convert a {@link Character}
 * (or a value that can be converted to a {@link Boolean} via a {@link Converter}) into an
 * {@link AtomicBoolean}.  The original test passed {@link Boolean} and {@link String} instances
 * directly, which caused a {@code ClassCastException} because the implementation attempts to
 * cast the input to {@code Character} before delegating to the {@code Converter}.  This fixed
 * test supplies {@code Character} values for the direct conversion cases and uses a mocked
 * {@code Converter} for other object types.
 */
public class CharacterConversions_toAtomicBoolean_11_SBTest {

    @Test
    public void testToAtomicBoolean_withCharacterValues() {
        // 't' and 'T' should be interpreted as true
        AtomicBoolean abTrueLower = CharacterConversions.toAtomicBoolean('t', null);
        assertTrue("AtomicBoolean should be true for character 't'", abTrueLower.get());

        AtomicBoolean abTrueUpper = CharacterConversions.toAtomicBoolean('T', null);
        assertTrue("AtomicBoolean should be true for character 'T'", abTrueUpper.get());

        // 'f' and 'F' should be interpreted as false
        AtomicBoolean abFalseLower = CharacterConversions.toAtomicBoolean('f', null);
        assertFalse("AtomicBoolean should be false for character 'f'", abFalseLower.get());

        AtomicBoolean abFalseUpper = CharacterConversions.toAtomicBoolean('F', null);
        assertFalse("AtomicBoolean should be false for character 'F'", abFalseUpper.get());
    }

    @Test
    public void testToAtomicBoolean_usingConverter() {
        // Use a mocked Converter to verify delegation for non‑Character objects
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();

        // Simulate the Converter returning Boolean.TRUE for the custom object
        Mockito.when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromConverter = CharacterConversions.toAtomicBoolean(customObj, mockConverter);
        assertTrue("AtomicBoolean should reflect the value supplied by the Converter", abFromConverter.get());

        // Verify that the Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(customObj, Boolean.class);
    }

    @Test
    public void testToAtomicBoolean_usingConverterReturningFalse() {
        // Verify that a false Boolean returned by the Converter yields a false AtomicBoolean
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();

        Mockito.when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.FALSE);

        AtomicBoolean abFromConverter = CharacterConversions.toAtomicBoolean(customObj, mockConverter);
        assertFalse("AtomicBoolean should reflect the false value supplied by the Converter", abFromConverter.get());

        Mockito.verify(mockConverter).convert(customObj, Boolean.class);
    }
}
