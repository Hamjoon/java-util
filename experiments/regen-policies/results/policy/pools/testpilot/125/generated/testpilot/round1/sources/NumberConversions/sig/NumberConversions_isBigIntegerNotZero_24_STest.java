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
        // Create a mock Converter – its behaviour will be defined per‑scenario
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct BigInteger that is non‑zero → should be true
        assertTrue(NumberConversions.isBigIntegerNotZero(new BigInteger("10"), mockConverter));

        // 2. Direct BigInteger that is zero → should be false
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));

        // 3. Null input → should be false
        assertFalse(NumberConversions.isBigIntegerNotZero(null, mockConverter));

        // 4. Non‑BigInteger input, converter returns a non‑zero BigInteger → true
        Mockito.when(mockConverter.convert("123", BigInteger.class))
               .thenReturn(new BigInteger("123"));
        assertTrue(NumberConversions.isBigIntegerNotZero("123", mockConverter));

        // 5. Non‑BigInteger input, converter returns zero BigInteger → false
        Mockito.when(mockConverter.convert("0", BigInteger.class))
               .thenReturn(BigInteger.ZERO);
        assertFalse(NumberConversions.isBigIntegerNotZero("0", mockConverter));

        // 6. Non‑BigInteger input, converter returns null → false
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(null);
        assertFalse(NumberConversions.isBigIntegerNotZero("abc", mockConverter));
    }
}
