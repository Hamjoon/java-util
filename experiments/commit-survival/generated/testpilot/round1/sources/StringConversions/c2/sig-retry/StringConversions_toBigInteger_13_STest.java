package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBigInteger(Object, Converter)}.
 */
public class StringConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // 1. Null source should return null (converter is irrelevant)
        assertNull("Null source must produce null", StringConversions.toBigInteger(null, null));

        // 2. String source – normal decimal representation
        String decimalString = "12345678901234567890";
        BigInteger expectedFromString = new BigInteger(decimalString);
        assertEquals("String numeric conversion failed",
                expectedFromString,
                StringConversions.toBigInteger(decimalString, null));

        // 3. Integer source – should be converted to a BigInteger with the same value
        Integer intValue = 42;
        assertEquals("Integer conversion failed",
                BigInteger.valueOf(intValue.longValue()),
                StringConversions.toBigInteger(intValue, null));

        // 4. Long source – should be converted to a BigInteger with the same value
        Long longValue = 123L;
        assertEquals("Long conversion failed",
                BigInteger.valueOf(longValue),
                StringConversions.toBigInteger(longValue, null));

        // 5. Unsupported type – the method must delegate to the supplied Converter
        Object unsupported = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger delegatedResult = new BigInteger("999");
        // Note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(unsupported, BigInteger.class)).thenReturn(delegatedResult);

        BigInteger actualDelegated = StringConversions.toBigInteger(unsupported, mockConverter);
        assertSame("Delegated conversion did not return the expected instance", delegatedResult, actualDelegated);
        Mockito.verify(mockConverter).convert(unsupported, BigInteger.class);
    }
}
