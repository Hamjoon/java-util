package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toBigDecimal(Object, Converter)}.
 */
public class BigIntegerConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Direct conversion from BigInteger
        BigInteger bigInt = new BigInteger("12345678901234567890");
        BigDecimal expectedFromBigInt = new BigDecimal(bigInt);
        BigDecimal actualFromBigInt = BigIntegerConversions.toBigDecimal(bigInt, null);
        assertEquals("BigInteger should be converted to equivalent BigDecimal", expectedFromBigInt, actualFromBigInt);

        // 2. Direct conversion from a numeric String
        String numericString = "98765.4321";
        BigDecimal expectedFromString = new BigDecimal(numericString);
        BigDecimal actualFromString = BigIntegerConversions.toBigDecimal(numericString, null);
        assertEquals("String containing a numeric value should be converted to BigDecimal", expectedFromString, actualFromString);

        // 3. Direct conversion from a primitive wrapper (Double)
        Double doubleValue = 12345.6789;
        BigDecimal expectedFromDouble = BigDecimal.valueOf(doubleValue);
        BigDecimal actualFromDouble = BigIntegerConversions.toBigDecimal(doubleValue, null);
        assertEquals("Double should be converted to BigDecimal via valueOf", expectedFromDouble, actualFromDouble);

        // 4. Delegation to the provided Converter for an unsupported type
        Object unknown = new Object();
        BigDecimal delegatedResult = new BigDecimal("555.55");
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, BigDecimal.class)).thenReturn(delegatedResult);

        BigDecimal actualDelegated = BigIntegerConversions.toBigDecimal(unknown, mockConverter);
        assertSame("When type is not directly supported, the method should delegate to the Converter",
                delegatedResult, actualDelegated);
        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, BigDecimal.class);
    }
}
