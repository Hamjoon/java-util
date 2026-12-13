package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BigIntegerConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Null input should return null
        assertNull(BigIntegerConversions.toBigDecimal(null, null));

        // 2. Direct BigInteger conversion
        BigInteger bigInt = new BigInteger("12345678901234567890");
        BigDecimal expectedFromBigInt = new BigDecimal(bigInt);
        BigDecimal actualFromBigInt = BigIntegerConversions.toBigDecimal(bigInt, null);
        assertEquals(expectedFromBigInt, actualFromBigInt);

        // 3. String conversion – should parse without delegating to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "98765.4321";
        BigDecimal expectedFromString = new BigDecimal(numericString);
        BigDecimal actualFromString = BigIntegerConversions.toBigDecimal(numericString, mockConverter);
        assertEquals(expectedFromString, actualFromString);
        // Verify that the mock Converter was never used for a simple String conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
