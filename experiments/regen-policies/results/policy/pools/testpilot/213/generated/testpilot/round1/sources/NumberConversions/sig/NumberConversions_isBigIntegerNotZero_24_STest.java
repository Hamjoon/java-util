package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;

/**
 * Tests for {@link NumberConversions#isBigIntegerNotZero(Object, Converter)}.
 */
public class NumberConversions_isBigIntegerNotZero_24_STest {

    @Test
    public void testIsBigIntegerNotZero() {
        // Create a mock Converter that can turn Strings into BigIntegers
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("123"), Mockito.eq(BigInteger.class)))
               .thenReturn(new BigInteger("123"));
        Mockito.when(mockConverter.convert(Mockito.eq("0"), Mockito.eq(BigInteger.class)))
               .thenReturn(BigInteger.ZERO);
        Mockito.when(mockConverter.convert(Mockito.eq("abc"), Mockito.eq(BigInteger.class)))
               .thenReturn(null);

        // Direct BigInteger values
        assertTrue("Non‑zero BigInteger should be true", NumberConversions.isBigIntegerNotZero(new BigInteger("5"), mockConverter));
        assertFalse("Zero BigInteger should be false", NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));

        // Values that require conversion via the Converter
        assertTrue("String \"123\" converted to non‑zero BigInteger should be true", NumberConversions.isBigIntegerNotZero("123", mockConverter));
        assertFalse("String \"0\" converted to zero BigInteger should be false", NumberConversions.isBigIntegerNotZero("0", mockConverter));

        // Conversion that yields null (cannot be interpreted as a BigInteger)
        assertFalse("Unconvertible value should be false", NumberConversions.isBigIntegerNotZero("abc", mockConverter));
    }
}
