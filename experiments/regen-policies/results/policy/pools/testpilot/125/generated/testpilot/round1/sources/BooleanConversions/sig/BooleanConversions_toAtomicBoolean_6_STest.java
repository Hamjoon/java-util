package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;

public class BooleanConversions_toAtomicBoolean_6_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Direct Boolean conversion without using a Converter
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // 2. String conversion (case‑insensitive)
        AtomicBoolean abStrTrue = BooleanConversions.toAtomicBoolean("true", null);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        AtomicBoolean abStrFalse = BooleanConversions.toAtomicBoolean("false", null);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // 3. Numeric conversion (non‑zero => true, zero => false)
        AtomicBoolean abNumNonZero = BooleanConversions.toAtomicBoolean(42, null);
        assertNotNull(abNumNonZero);
        assertTrue(abNumNonZero.get());

        AtomicBoolean abNumZero = BooleanConversions.toAtomicBoolean(0, null);
        assertNotNull(abNumZero);
        assertFalse(abNumZero.get());

        // 4. Custom object conversion using a mocked Converter
        Object custom = new Object();
        Converter mockConverter = mock(Converter.class);
        // Assume the Converter API: <T> T convert(Object from, Class<T> toClass)
        when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = BooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertNotNull(abCustom);
        assertTrue(abCustom.get());

        // Verify that the mock was invoked exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(custom, Boolean.class);
    }
}
