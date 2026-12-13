package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions.integerTypeToBigDecimal(Object, Converter)
 */
public class NumberConversions_integerTypeToBigDecimal_15_STest {

    // Simple custom class to simulate a non‑standard integer type
    static class MyNumber {
        private final int value;
        MyNumber(int value) { this.value = value; }
        int getValue() { return value; }
    }

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Direct integer types – converter not needed (null is acceptable)
        assertEquals(new BigDecimal(42), NumberConversions.integerTypeToBigDecimal(Integer.valueOf(42), null));
        assertEquals(new BigDecimal(1234567890123L), NumberConversions.integerTypeToBigDecimal(Long.valueOf(1234567890123L), null));
        assertEquals(new BigDecimal(5), NumberConversions.integerTypeToBigDecimal(Byte.valueOf((byte)5), null));
        assertEquals(new BigDecimal(7), NumberConversions.integerTypeToBigDecimal(Short.valueOf((short)7), null));
        assertEquals(new BigDecimal(new BigInteger("999")), NumberConversions.integerTypeToBigDecimal(new BigInteger("999"), null));

        // Custom integer‑like type – conversion should be delegated to the supplied Converter
        MyNumber my = new MyNumber(10);
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(my), Mockito.eq(BigDecimal.class)))
               .thenReturn(new BigDecimal(10));

        BigDecimal result = NumberConversions.integerTypeToBigDecimal(my, mockConverter);
        assertEquals(new BigDecimal(10), result);
        Mockito.verify(mockConverter).convert(my, BigDecimal.class);
    }
}
