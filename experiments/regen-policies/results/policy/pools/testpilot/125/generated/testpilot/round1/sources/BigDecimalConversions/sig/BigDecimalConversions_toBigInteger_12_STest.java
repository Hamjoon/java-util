package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class BigDecimalConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // 1) Direct conversion from a BigDecimal – the fractional part should be discarded.
        BigDecimal bd = new BigDecimal("123.987");
        BigInteger fromBigDecimal = BigDecimalConversions.toBigInteger(bd, null);
        assertEquals(new BigInteger("123"), fromBigDecimal);

        // 2) When the source object is not a Number, the method should delegate to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "delegatedString";
        BigInteger delegatedResult = new BigInteger("555");
        Mockito.when(mockConverter.convert(source, BigInteger.class)).thenReturn(delegatedResult);

        BigInteger fromConverter = BigDecimalConversions.toBigInteger(source, mockConverter);
        assertSame(delegatedResult, fromConverter);
        Mockito.verify(mockConverter).convert(source, BigInteger.class);
    }
}
