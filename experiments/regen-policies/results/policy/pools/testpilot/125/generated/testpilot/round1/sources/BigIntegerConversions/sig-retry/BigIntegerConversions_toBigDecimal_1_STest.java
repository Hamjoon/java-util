package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class BigIntegerConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // -----------------------------------------------------------------
        // 1. Null source should return null (no conversion should be attempted)
        // -----------------------------------------------------------------
        Converter nullSourceConverter = Mockito.mock(Converter.class);
        assertNull(BigIntegerConversions.toBigDecimal(null, nullSourceConverter));
        // ensure the converter was never invoked for a null source
        Mockito.verifyNoInteractions(nullSourceConverter);

        // -----------------------------------------------------------------
        // 2. Direct conversion from BigInteger
        // -----------------------------------------------------------------
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        BigDecimal fromBigInt = BigIntegerConversions.toBigDecimal(bigInt, null);
        assertEquals(new BigDecimal(bigInt), fromBigInt);

        // -----------------------------------------------------------------
        // 3. Conversion from a numeric String
        // -----------------------------------------------------------------
        String numericString = "98765.4321";
        BigDecimal fromString = BigIntegerConversions.toBigDecimal(numericString, null);
        assertEquals(new BigDecimal(numericString), fromString);

        // -----------------------------------------------------------------
        // 4. Conversion from a Number (Long)
        // -----------------------------------------------------------------
        Long longValue = 42L;
        BigDecimal fromLong = BigIntegerConversions.toBigDecimal(longValue, null);
        assertEquals(BigDecimal.valueOf(longValue), fromLong);

        // -----------------------------------------------------------------
        // 5. Delegation to a custom Converter for an unsupported type
        // -----------------------------------------------------------------
        Object unknown = new Object();
        BigDecimal delegatedResult = new BigDecimal("1.23");
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, BigDecimal.class)).thenReturn(delegatedResult);

        BigDecimal fromUnknown = BigIntegerConversions.toBigDecimal(unknown, mockConverter);
        assertSame(delegatedResult, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, BigDecimal.class);
    }
}
