package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toAtomicBoolean_6_STest {

    @Test
    public void testToAtomicBoolean() {
        /* --------------------------------------------------------------
         * 1. Direct Boolean conversion – no Converter needed.
         * -------------------------------------------------------------- */
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        /* --------------------------------------------------------------
         * 2. String and numeric conversion – must be delegated to a Converter.
         * -------------------------------------------------------------- */
        Converter mockConverter = mock(Converter.class);

        // String handling
        when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("false", Boolean.class)).thenReturn(Boolean.FALSE);

        // Numeric handling (non‑zero => true, zero => false)
        when(mockConverter.convert(42, Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert(0, Boolean.class)).thenReturn(Boolean.FALSE);

        // Custom object handling (demonstrates that the mock works for any object)
        Object custom = new Object();
        when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        // 2a. String "true"
        AtomicBoolean abStrTrue = BooleanConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        // 2b. String "false"
        AtomicBoolean abStrFalse = BooleanConversions.toAtomicBoolean("false", mockConverter);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // 3a. Numeric non‑zero
        AtomicBoolean abNumNonZero = BooleanConversions.toAtomicBoolean(42, mockConverter);
        assertNotNull(abNumNonZero);
        assertTrue(abNumNonZero.get());

        // 3b. Numeric zero
        AtomicBoolean abNumZero = BooleanConversions.toAtomicBoolean(0, mockConverter);
        assertNotNull(abNumZero);
        assertFalse(abNumZero.get());

        /* --------------------------------------------------------------
         * 4. Custom object conversion using the same mocked Converter.
         * -------------------------------------------------------------- */
        AtomicBoolean abCustom = BooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertNotNull(abCustom);
        assertTrue(abCustom.get());

        // Verify that the mock was invoked exactly once for each distinct argument.
        verify(mockConverter, times(1)).convert("true", Boolean.class);
        verify(mockConverter, times(1)).convert("false", Boolean.class);
        verify(mockConverter, times(1)).convert(42, Boolean.class);
        verify(mockConverter, times(1)).convert(0, Boolean.class);
        verify(mockConverter, times(1)).convert(custom, Boolean.class);
    }
}
