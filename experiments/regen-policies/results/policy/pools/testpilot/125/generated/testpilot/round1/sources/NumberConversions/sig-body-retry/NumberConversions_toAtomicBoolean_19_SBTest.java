package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicBoolean_19_SBTest {

    @Test
    public void testToAtomicBoolean_ZeroValue() {
        // The method under test works directly with Number instances.
        // Provide a numeric value and a mock Converter (which should not be used).
        Converter mockConverter = mock(Converter.class);

        AtomicBoolean result = NumberConversions.toAtomicBoolean(0L, mockConverter);
        assertFalse("AtomicBoolean should be false when the numeric value is 0", result.get());

        // No conversion should have been attempted because the input is already a Number.
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToAtomicBoolean_NonZeroValue() {
        // Again use a numeric value; the mock Converter must remain untouched.
        Converter mockConverter = mock(Converter.class);

        AtomicBoolean result = NumberConversions.toAtomicBoolean(42L, mockConverter);
        assertTrue("AtomicBoolean should be true when the numeric value is non‑zero", result.get());

        // Ensure the mock was never called.
        verifyNoInteractions(mockConverter);
    }
}
