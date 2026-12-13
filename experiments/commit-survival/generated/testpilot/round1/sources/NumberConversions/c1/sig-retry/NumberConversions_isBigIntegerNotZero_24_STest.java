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
        // Create a mock Converter – we will program its behaviour for specific inputs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should be considered "zero" → false.
        assertFalse(NumberConversions.isBigIntegerNotZero(null, mockConverter));

        // 2. Direct BigInteger.ZERO should be false.
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));

        // 3. Any non‑zero BigInteger should be true.
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(5), mockConverter));

        // 4. A String that the converter can turn into a non‑zero BigInteger → true.
        String str = "42";
        BigInteger bi42 = new BigInteger("42");
        Mockito.when(mockConverter.convert(str, BigInteger.class)).thenReturn(bi42);
        assertTrue(NumberConversions.isBigIntegerNotZero(str, mockConverter));

        // 5. A String that the converter turns into zero → false.
        String zeroStr = "0";
        Mockito.when(mockConverter.convert(zeroStr, BigInteger.class)).thenReturn(BigInteger.ZERO);
        assertFalse(NumberConversions.isBigIntegerNotZero(zeroStr, mockConverter));

        // 6. An object that the converter cannot convert – we simulate this by returning
        //    BigInteger.ZERO (the method treats a null conversion as zero, avoiding NPE).
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, BigInteger.class)).thenReturn(BigInteger.ZERO);
        assertFalse(NumberConversions.isBigIntegerNotZero(unknown, mockConverter));
    }
}
