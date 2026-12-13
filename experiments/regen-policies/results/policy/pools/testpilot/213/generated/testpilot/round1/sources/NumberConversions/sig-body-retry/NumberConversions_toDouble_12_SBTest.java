package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
public class NumberConversions_toDouble_12_SBTest {

    @Test
    public void testToDouble() {
        // Simple numeric types
        assertEquals(42.0, NumberConversions.toDouble(Integer.valueOf(42), null), 0.0);
        assertEquals(-3.14, NumberConversions.toDouble(Double.valueOf(-3.14), null), 0.0);
        assertEquals(2.5, NumberConversions.toDouble(Float.valueOf(2.5f), null), 0.0);
        assertEquals(1234567890123L, NumberConversions.toDouble(Long.valueOf(1234567890123L), null), 0.0);

        // Big numbers
        assertEquals(1.2345, NumberConversions.toDouble(new BigDecimal("1.2345"), null), 0.0);
        assertEquals(9876543210.0, NumberConversions.toDouble(new BigInteger("9876543210"), null), 0.0);

        // Verify that the Converter argument is ignored (no interaction)
        Converter mockConverter = Mockito.mock(Converter.class);
        double result = NumberConversions.toDouble(Integer.valueOf(7), mockConverter);
        assertEquals(7.0, result, 0.0);
        // Updated to the correct Mockito method for verifying no interactions
        Mockito.verifyNoInteractions(mockConverter);

        // Non‑Number input should throw ClassCastException
        try {
            NumberConversions.toDouble("not a number", null);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
