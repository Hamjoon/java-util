package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toAtomicLong(Object, Converter)}.
 */
public class BooleanConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // -----------------------------------------------------------------
        // 1. Boolean values are converted directly without using the Converter.
        // -----------------------------------------------------------------
        AtomicLong trueResult = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertEquals(new AtomicLong(1L), trueResult);

        AtomicLong falseResult = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(new AtomicLong(0L), falseResult);

        // Verify that a Converter passed for a boolean is never invoked.
        Converter booleanMock = Mockito.mock(Converter.class);
        BooleanConversions.toAtomicLong(Boolean.TRUE, booleanMock);
        Mockito.verifyZeroInteractions(booleanMock);

        // -----------------------------------------------------------------
        // 2. Non‑boolean values are delegated to the supplied Converter.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(123L);
        // The mock is programmed to return `expected` when asked to convert the String "123".
        Mockito.when(mockConverter.convert("123", AtomicLong.class)).thenReturn(expected);

        AtomicLong actual = BooleanConversions.toAtomicLong("123", mockConverter);
        // The method should return exactly the object supplied by the mock.
        assertSame("The returned AtomicLong should be the one provided by the Converter",
                   expected, actual);

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", AtomicLong.class);
    }
}
