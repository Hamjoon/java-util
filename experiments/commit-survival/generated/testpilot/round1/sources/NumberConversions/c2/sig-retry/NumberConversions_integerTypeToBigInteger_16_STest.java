package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class NumberConversions_integerTypeToBigInteger_16_STest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // direct integer types – no converter needed
        assertEquals(BigInteger.valueOf(5), NumberConversions.integerTypeToBigInteger(Integer.valueOf(5), null));
        assertEquals(BigInteger.valueOf(123L), NumberConversions.integerTypeToBigInteger(Long.valueOf(123L), null));
        assertEquals(BigInteger.valueOf(7), NumberConversions.integerTypeToBigInteger(Short.valueOf((short) 7), null));
        assertEquals(BigInteger.valueOf(-3), NumberConversions.integerTypeToBigInteger(Byte.valueOf((byte) -3), null));

        // already a BigInteger – should be returned unchanged (value equality is sufficient)
        BigInteger original = new BigInteger("999");
        assertEquals(original, NumberConversions.integerTypeToBigInteger(original, null));

        // null input – should return null
        assertNull(NumberConversions.integerTypeToBigInteger(null, null));

        // non‑integer type – delegate to Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("12345", BigInteger.class)).thenReturn(BigInteger.valueOf(12345));

        BigInteger fromConverter = NumberConversions.integerTypeToBigInteger("12345", mockConverter);
        assertEquals(BigInteger.valueOf(12345), fromConverter);
        Mockito.verify(mockConverter).convert("12345", BigInteger.class);
    }
}
