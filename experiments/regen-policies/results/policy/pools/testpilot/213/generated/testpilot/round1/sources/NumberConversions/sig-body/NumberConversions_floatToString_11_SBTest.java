package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_floatToString_11_SBTest {

    @Test
    public void testFloatToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Zero value should be converted to the literal "0"
        Float zero = 0.0f;
        String zeroResult = NumberConversions.floatToString(zero, mockConverter);
        assertEquals("0", zeroResult);

        // Negative zero is also considered zero (float equality)
        Float negZero = -0.0f;
        String negZeroResult = NumberConversions.floatToString(negZero, mockConverter);
        assertEquals("0", negZeroResult);

        // Non‑zero value should be delegated to Object.toString()
        Float nonZero = 1.23f;
        String nonZeroResult = NumberConversions.floatToString(nonZero, mockConverter);
        assertEquals(nonZero.toString(), nonZeroResult);

        // Verify that the converter is never used (method does not call any Converter methods)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
