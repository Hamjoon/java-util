package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toLong(Object, Converter)}.
 */
public class BooleanConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. Direct Boolean conversion – true should become 1L, false 0L.
        // -----------------------------------------------------------------
        Converter unusedMock = Mockito.mock(Converter.class); // not used for booleans
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, unusedMock);
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, unusedMock);
        assertEquals(Long.valueOf(1L), trueResult);
        assertEquals(Long.valueOf(0L), falseResult);
        // Verify that the mock was never consulted for pure Boolean values.
        Mockito.verifyZeroInteractions(unusedMock);

        // -----------------------------------------------------------------
        // 2. Non‑Boolean input should be delegated to the supplied Converter.
        // -----------------------------------------------------------------
        Converter fallbackMock = Mockito.mock(Converter.class);
        // Define the behaviour of the mock: when asked to convert the String "123"
        // to a Long, it returns 123L.
        Mockito.when(fallbackMock.convert("123", Long.class)).thenReturn(123L);

        Long convertedResult = BooleanConversions.toLong("123", fallbackMock);
        assertEquals(Long.valueOf(123L), convertedResult);

        // Verify that the converter was invoked exactly once with the expected args.
        Mockito.verify(fallbackMock, Mockito.times(1)).convert("123", Long.class);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(fallbackMock);
    }
}
