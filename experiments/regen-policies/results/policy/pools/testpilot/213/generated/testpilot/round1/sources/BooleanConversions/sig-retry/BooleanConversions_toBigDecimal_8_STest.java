package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal_BooleanTrue() {
        // Create a mock Converter – it will only be used for non‑Boolean inputs.
        Converter mockConverter = mock(Converter.class);

        // Boolean true should become BigDecimal.ONE
        BigDecimal resultTrue = BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter);
        assertEquals("Boolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);
    }

    @Test
    public void testToBigDecimal_BooleanFalse() {
        Converter mockConverter = mock(Converter.class);

        // Boolean false should become BigDecimal.ZERO
        BigDecimal resultFalse = BooleanConversions.toBigDecimal(Boolean.FALSE, mockConverter);
        assertEquals("Boolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput_ThrowsNPE() {
        Converter mockConverter = mock(Converter.class);

        // The current implementation does not guard against null, so a NPE is expected.
        BooleanConversions.toBigDecimal(null, mockConverter);
    }

    @Test
    public void testToBigDecimal_NonBooleanDelegatedToConverter() {
        // 4. Non‑Boolean input should be delegated to the supplied Converter.
        Converter mockConverter = mock(Converter.class);
        Integer nonBoolean = Integer.valueOf(42);
        BigDecimal expectedFromConverter = new BigDecimal("42");

        // Set up the mock to return a specific BigDecimal when asked to convert an Integer.
        when(mockConverter.convert(nonBoolean, BigDecimal.class)).thenReturn(expectedFromConverter);

        BigDecimal resultFromConverter = BooleanConversions.toBigDecimal(nonBoolean, mockConverter);
        assertEquals("Non‑Boolean input should be delegated to the Converter",
                     expectedFromConverter, resultFromConverter);

        // Verify that the mock was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(nonBoolean, BigDecimal.class);
    }
}
