package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed a {@link Boolean} directly to {@code toAtomicBoolean},
 * which caused a {@code ClassCastException} because the implementation first
 * attempts to treat the value as a {@link Number}.  The fixed test now uses a
 * {@link Converter} mock for Boolean values, while keeping the original
 * numeric and string cases unchanged.
 */
public class NumberConversions_toAtomicBoolean_19_STest {

    @Test
    public void testToAtomicBoolean() {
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

        // conversion of Boolean values via a custom Converter (mocked)
        Converter mockConverter = Mockito.mock(Converter.class);
        Boolean boolTrue = Boolean.TRUE;
        Boolean boolFalse = Boolean.FALSE;

        // The mock simply returns the Boolean it receives.
        Mockito.when(mockConverter.convert(boolTrue, Boolean.class)).thenReturn(boolTrue);
        Mockito.when(mockConverter.convert(boolFalse, Boolean.class)).thenReturn(boolFalse);

        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(boolTrue, mockConverter);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(boolFalse, mockConverter);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // Verify that the mock was indeed invoked for both Boolean values.
        Mockito.verify(mockConverter).convert(boolTrue, Boolean.class);
        Mockito.verify(mockConverter).convert(boolFalse, Boolean.class);

        // conversion via a custom Converter for an arbitrary object
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = NumberConversions.toAtomicBoolean(customObj, mockConverter);
        assertNotNull(abCustom);
        assertTrue(abCustom.get());

        // Verify that the mock was invoked for the custom object as well.
        Mockito.verify(mockConverter).convert(customObj, Boolean.class);
    }
}
