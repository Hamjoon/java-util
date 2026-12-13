package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import static org.mockito.Mockito.*;

public class BooleanConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // Create a mock Converter – it will only be used for non‑Boolean inputs.
        Converter mockConverter = mock(Converter.class);

        // 1. Boolean true should become BigDecimal.ONE
        BigDecimal resultTrue = BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter);
        assertEquals("Boolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);

        // 2. Boolean false should become BigDecimal.ZERO
        BigDecimal resultFalse = BooleanConversions.toBigDecimal(Boolean.FALSE, mockConverter);
        assertEquals("Boolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);

        // 3. Null input should return null (the method is expected to handle null gracefully)
        BigDecimal resultNull = BooleanConversions.toBigDecimal(null, mockConverter);
        assertNull("Null input should result in null", resultNull);

        // 4. Non‑Boolean input should be delegated to the supplied Converter.
        //    Set up the mock to return a specific BigDecimal when asked to convert an Integer.
        Integer nonBoolean = Integer.valueOf(42);
        BigDecimal expectedFromConverter = new BigDecimal("42");
        when(mockConverter.convert(nonBoolean, BigDecimal.class)).thenReturn(expectedFromConverter);

        BigDecimal resultFromConverter = BooleanConversions.toBigDecimal(nonBoolean, mockConverter);
        assertEquals("Non‑Boolean input should be delegated to the Converter",
                     expectedFromConverter, resultFromConverter);

        // Verify that the mock was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(nonBoolean, BigDecimal.class);
    }
}
