package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 */
public class NumberConversions_toAtomicBoolean_19_STest {

    @Test
    public void testToAtomicBoolean() {
        // direct Boolean values
        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // numeric conversion (non‑zero => true, zero => false)
        AtomicBoolean abOne = NumberConversions.toAtomicBoolean(Integer.valueOf(1), null);
        assertNotNull(abOne);
        assertTrue(abOne.get());

        AtomicBoolean abZero = NumberConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertNotNull(abZero);
        assertFalse(abZero.get());

        // String conversion (case‑insensitive)
        AtomicBoolean abStrTrue = NumberConversions.toAtomicBoolean("true", null);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        AtomicBoolean abStrFalse = NumberConversions.toAtomicBoolean("false", null);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // conversion via a custom Converter (mocked)
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library expects the converter to be asked for a Boolean conversion.
        Mockito.when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = NumberConversions.toAtomicBoolean(customObj, mockConverter);
        assertNotNull(abCustom);
        assertTrue(abCustom.get());

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter).convert(customObj, Boolean.class);
    }
}
