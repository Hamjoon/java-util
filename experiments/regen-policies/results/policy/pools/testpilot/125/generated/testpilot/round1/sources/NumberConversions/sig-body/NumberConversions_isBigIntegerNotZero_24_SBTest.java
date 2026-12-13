package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link NumberConversions#isBigIntegerNotZero(Object, Converter)}.
 */
public class NumberConversions_isBigIntegerNotZero_24_SBTest {

    @Test
    public void testIsBigIntegerNotZero() {
        // Positive non‑zero value should return true
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, null));

        // Negative non‑zero value should also return true
        assertTrue(NumberConversions.isBigIntegerNotZero(new BigInteger("-12345678901234567890"), null));

        // Zero should return false
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, null));

        // Passing an object that is not a BigInteger should result in a ClassCastException
        try {
            NumberConversions.isBigIntegerNotZero(Integer.valueOf(5), null);
            fail("Expected ClassCastException when passing a non‑BigInteger object");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
