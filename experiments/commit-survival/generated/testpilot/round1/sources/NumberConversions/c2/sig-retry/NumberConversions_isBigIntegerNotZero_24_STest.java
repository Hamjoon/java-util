package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#isBigIntegerNotZero(Object, Converter)}.
 */
public class NumberConversions_isBigIntegerNotZero_24_STest {

    /**
     * The current implementation of {@code isBigIntegerNotZero} does not guard against a {@code null}
     * first argument and throws a {@link NullPointerException}. This test verifies that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testIsBigIntegerNotZero_NullInputThrows() {
        Converter mockConverter = Mockito.mock(Converter.class);
        // This call is expected to throw NPE because the method does not handle null.
        NumberConversions.isBigIntegerNotZero(null, mockConverter);
    }

    /**
     * Verify the method's behaviour for non‑null inputs.
     */
    @Test
    public void testIsBigIntegerNotZero_NonNullInputs() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Objects that are not a BigInteger should return false.
        assertFalse("String should return false",
                NumberConversions.isBigIntegerNotZero("123", mockConverter));
        assertFalse("Integer should return false",
                NumberConversions.isBigIntegerNotZero(Integer.valueOf(5), mockConverter));

        // 2. A BigInteger equal to zero must return false.
        assertFalse("BigInteger.ZERO should return false",
                NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));

        // 3. Positive non‑zero BigInteger must return true.
        assertTrue("BigInteger.ONE should return true",
                NumberConversions.isBigIntegerNotZero(BigInteger.ONE, mockConverter));

        // 4. Negative non‑zero BigInteger must also return true.
        assertTrue("BigInteger.valueOf(-5) should return true",
                NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(-5), mockConverter));
    }
}
