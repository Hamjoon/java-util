package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 */
public class CharacterConversions_toAtomicBoolean_11_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Direct Boolean input without a Converter
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // 2. String input that the internal toBoolean logic can handle (e.g., "true"/"false")
        AtomicBoolean abFromStringTrue = CharacterConversions.toAtomicBoolean("true", null);
        assertNotNull(abFromStringTrue);
        assertTrue(abFromStringTrue.get());

        AtomicBoolean abFromStringFalse = CharacterConversions.toAtomicBoolean("false", null);
        assertNotNull(abFromStringFalse);
        assertFalse(abFromStringFalse.get());

        // 3. Use a mocked Converter to control the conversion result.
        //    The mock will be asked to convert the value "yes" to a Boolean and will return Boolean.TRUE.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromMock = CharacterConversions.toAtomicBoolean("yes", mockConverter);
        assertNotNull(abFromMock);
        assertTrue(abFromMock.get());

        // Verify that the mock was indeed invoked with the expected arguments.
        Mockito.verify(mockConverter).convert("yes", Boolean.class);
    }
}
