package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_doubleToString_14_SBTest {

    @Test
    public void testDoubleToString() {
        // 1. Zero value should be converted to the literal "0"
        String zeroResult = NumberConversions.doubleToString(Double.valueOf(0.0), null);
        assertEquals("0", zeroResult);

        // 2. Negative zero is considered equal to zero in double comparison
        String negZeroResult = NumberConversions.doubleToString(Double.valueOf(-0.0), null);
        assertEquals("0", negZeroResult);

        // 3. Non‑zero double should be delegated to Double.toString()
        Double nonZero = Double.valueOf(123.456);
        String nonZeroResult = NumberConversions.doubleToString(nonZero, null);
        assertEquals(nonZero.toString(), nonZeroResult);

        // 4. Verify that the converter argument is ignored (pass a mock)
        Converter mockConverter = Mockito.mock(Converter.class);
        String withMockResult = NumberConversions.doubleToString(Double.valueOf(1.0), mockConverter);
        assertEquals("1.0", withMockResult);
        // No interaction with the mock is expected
        Mockito.verifyNoInteractions(mockConverter);

        // 5. Passing a non‑Double should cause a ClassCastException
        try {
            NumberConversions.doubleToString(Integer.valueOf(5), null);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
