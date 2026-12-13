package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that will be used only for non‑Boolean inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(Long.class)))
               .thenReturn(new AtomicLong(42L));

        // Act & Assert – Boolean true should become 1L without invoking the Converter
        AtomicLong trueResult = AtomicBooleanConversions.toAtomicLong(Boolean.TRUE, mockConverter);
        assertNotNull("Result for Boolean.TRUE must not be null", trueResult);
        assertEquals("AtomicLong value for Boolean.TRUE should be 1", 1L, trueResult.get());

        // Act & Assert – Boolean false should become 0L without invoking the Converter
        AtomicLong falseResult = AtomicBooleanConversions.toAtomicLong(Boolean.FALSE, mockConverter);
        assertNotNull("Result for Boolean.FALSE must not be null", falseResult);
        assertEquals("AtomicLong value for Boolean.FALSE should be 0", 0L, falseResult.get());

        // Verify that the mock Converter was never called for the Boolean cases
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // Act – a non‑Boolean input should be delegated to the Converter
        AtomicLong intResult = AtomicBooleanConversions.toAtomicLong(42, mockConverter);
        assertNotNull("Result for Integer input must not be null", intResult);
        assertEquals("AtomicLong value for Integer input should be 42", 42L, intResult.get());

        // Verify that the Converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(42, Long.class);
    }
}
