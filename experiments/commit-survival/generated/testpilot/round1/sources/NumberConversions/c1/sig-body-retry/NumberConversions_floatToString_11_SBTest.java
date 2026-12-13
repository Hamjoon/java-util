package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_floatToString_11_SBTest {

    @Test
    public void testFloatToString() {
        // Prepare a mock Converter – the method under test should ignore it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Case 1: zero value should be converted to the literal "0"
        Float zero = 0f;
        String zeroResult = NumberConversions.floatToString(zero, mockConverter);
        assertEquals("0", zeroResult);

        // Case 2: non‑zero value should be delegated to Float.toString()
        Float nonZero = 3.14f;
        String nonZeroResult = NumberConversions.floatToString(nonZero, mockConverter);
        assertEquals(nonZero.toString(), nonZeroResult);

        // Verify that the Converter mock was never used
        // Using verifyNoMoreInteractions which is available in all supported Mockito versions
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
