package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class NumberConversions_isBigIntegerNotZero_24_SBTest {

    @Test
    public void testIsBigIntegerNotZero() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive (non‑zero) BigInteger values should return true
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, mockConverter));
        assertTrue(NumberConversions.isBigIntegerNotZero(new BigInteger("-12345678901234567890"), mockConverter));

        // Zero should return false
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));

        // Null should cause a NullPointerException (cast to BigInteger yields null, then compareTo is invoked)
        try {
            NumberConversions.isBigIntegerNotZero(null, mockConverter);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // Passing an object that is not a BigInteger should cause a ClassCastException
        try {
            NumberConversions.isBigIntegerNotZero(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException for non‑BigInteger argument");
        } catch (ClassCastException expected) {
            // expected behavior
        }
    }
}
