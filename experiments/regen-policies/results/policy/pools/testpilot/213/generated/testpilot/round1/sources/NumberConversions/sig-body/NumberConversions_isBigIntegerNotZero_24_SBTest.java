package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_isBigIntegerNotZero_24_SBTest {

    @Test
    public void testIsBigIntegerNotZero() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Zero should return false
        assertFalse(NumberConversions.isBigIntegerNotZero(java.math.BigInteger.ZERO, mockConverter));

        // Positive non‑zero should return true
        assertTrue(NumberConversions.isBigIntegerNotZero(java.math.BigInteger.ONE, mockConverter));

        // Negative non‑zero should also return true
        assertTrue(NumberConversions.isBigIntegerNotZero(java.math.BigInteger.valueOf(-5), mockConverter));

        // Passing a non‑BigInteger should throw ClassCastException
        try {
            NumberConversions.isBigIntegerNotZero(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException for non‑BigInteger argument");
        } catch (ClassCastException expected) {
            // expected
        }

        // Passing null should throw NullPointerException (cast succeeds, then compareTo on null)
        try {
            NumberConversions.isBigIntegerNotZero(null, mockConverter);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
