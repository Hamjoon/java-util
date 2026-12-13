package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_floatToString_11_SBTest {

    @Test
    public void testFloatToString() {
        // Arrange – a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Zero value should be converted to the literal "0"
        Float zero = 0.0f;
        String zeroResult = NumberConversions.floatToString(zero, mockConverter);
        assertEquals("0", zeroResult);

        // Negative zero is considered equal to 0f, so it should also return "0"
        Float negZero = -0.0f;
        String negZeroResult = NumberConversions.floatToString(negZero, mockConverter);
        assertEquals("0", negZeroResult);

        // Non‑zero value should be delegated to Float.toString()
        Float nonZero = 3.14f;
        String nonZeroResult = NumberConversions.floatToString(nonZero, mockConverter);
        assertEquals(nonZero.toString(), nonZeroResult);

        // NaN is not equal to 0f, so its string representation should be returned unchanged
        Float nan = Float.NaN;
        String nanResult = NumberConversions.floatToString(nan, mockConverter);
        assertEquals("NaN", nanResult);
    }
}
