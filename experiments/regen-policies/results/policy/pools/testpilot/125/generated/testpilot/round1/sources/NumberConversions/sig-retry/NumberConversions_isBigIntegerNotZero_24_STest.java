package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;

public class NumberConversions_isBigIntegerNotZero_24_STest {

    @Test
    public void testIsBigIntegerNotZero() {
        // 1. Direct BigInteger that is non‑zero → should be true
        Converter unusedConverter = Mockito.mock(Converter.class);
        assertTrue(NumberConversions.isBigIntegerNotZero(new BigInteger("10"), unusedConverter));

        // 2. Direct BigInteger that is zero → should be false
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, unusedConverter));

        // 3. Null input → should be false
        assertFalse(NumberConversions.isBigIntegerNotZero(null, unusedConverter));

        // 4. Non‑BigInteger input, converter returns a non‑zero BigInteger → true
        Converter mockConverterNonZero = Mockito.mock(Converter.class);
        Mockito.when(mockConverterNonZero.convert("123", BigInteger.class))
               .thenReturn(new BigInteger("123"));
        assertTrue(NumberConversions.isBigIntegerNotZero("123", mockConverterNonZero));

        // 5. Non‑BigInteger input, converter returns zero BigInteger → false
        Converter mockConverterZero = Mockito.mock(Converter.class);
        Mockito.when(mockConverterZero.convert("0", BigInteger.class))
               .thenReturn(BigInteger.ZERO);
        assertFalse(NumberConversions.isBigIntegerNotZero("0", mockConverterZero));

        // 6. Non‑BigInteger input, converter returns null → false
        Converter mockConverterNull = Mockito.mock(Converter.class);
        Mockito.when(mockConverterNull.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(null);
        assertFalse(NumberConversions.isBigIntegerNotZero("abc", mockConverterNull));
    }
}
