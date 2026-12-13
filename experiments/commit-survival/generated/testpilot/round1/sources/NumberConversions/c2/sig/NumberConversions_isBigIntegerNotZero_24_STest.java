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

    @Test
    public void testIsBigIntegerNotZero() {
        // Create a mock Converter – the current implementation of isBigIntegerNotZero does not
        // invoke any methods on it, but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should be considered “not a non‑zero BigInteger”.
        assertFalse("null should return false", NumberConversions.isBigIntegerNotZero(null, mockConverter));

        // 2. An object that is not a BigInteger should also return false.
        assertFalse("String should return false", NumberConversions.isBigIntegerNotZero("123", mockConverter));
        assertFalse("Integer should return false", NumberConversions.isBigIntegerNotZero(Integer.valueOf(5), mockConverter));

        // 3. A BigInteger equal to zero must return false.
        assertFalse("BigInteger.ZERO should return false", NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));

        // 4. Positive non‑zero BigInteger must return true.
        assertTrue("BigInteger.ONE should return true", NumberConversions.isBigIntegerNotZero(BigInteger.ONE, mockConverter));

        // 5. Negative non‑zero BigInteger must also return true.
        assertTrue("BigInteger.valueOf(-5) should return true", NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(-5), mockConverter));
    }
}
