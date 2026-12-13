package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 */
public class CharacterConversions_toAtomicBoolean_11_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Simple Boolean values – no Converter needed
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse("AtomicBoolean should be false for Boolean.FALSE", abFalse.get());

        // String values – the internal toBoolean should recognise "true"/"false"
        AtomicBoolean abStrTrue = CharacterConversions.toAtomicBoolean("true", null);
        assertTrue("AtomicBoolean should be true for string \"true\"", abStrTrue.get());

        AtomicBoolean abStrFalse = CharacterConversions.toAtomicBoolean("false", null);
        assertFalse("AtomicBoolean should be false for string \"false\"", abStrFalse.get());

        // Use a mocked Converter to verify delegation
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();

        // Simulate the Converter returning Boolean.TRUE for the custom object
        Mockito.when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromConverter = CharacterConversions.toAtomicBoolean(customObj, mockConverter);
        assertTrue("AtomicBoolean should reflect the value supplied by the Converter", abFromConverter.get());

        // Verify that the Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(customObj, Boolean.class);
    }
}
