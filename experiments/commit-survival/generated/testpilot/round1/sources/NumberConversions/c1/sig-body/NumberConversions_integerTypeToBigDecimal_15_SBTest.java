package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#integerTypeToBigDecimal(Object, Converter)}.
 */
public class NumberConversions_integerTypeToBigDecimal_15_SBTest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Arrange – create a mock Converter that simply returns the long value of the supplied integer object.
        Converter converter = Mockito.mock(Converter.class);

        // Integer
        Integer intVal = 5;
        Mockito.when(converter.convert(intVal, Long.class)).thenReturn(5L);
        // Long
        Long longVal = 1234567890123L;
        Mockito.when(converter.convert(longVal, Long.class)).thenReturn(1234567890123L);
        // Short
        Short shortVal = 7;
        Mockito.when(converter.convert(shortVal, Long.class)).thenReturn(7L);
        // Byte
        Byte byteVal = 2;
        Mockito.when(converter.convert(byteVal, Long.class)).thenReturn(2L);

        // Act & Assert – verify that the conversion yields the expected BigDecimal values.
        BigDecimal bdInt = NumberConversions.integerTypeToBigDecimal(intVal, converter);
        assertEquals(BigDecimal.valueOf(5L), bdInt);

        BigDecimal bdLong = NumberConversions.integerTypeToBigDecimal(longVal, converter);
        assertEquals(BigDecimal.valueOf(1234567890123L), bdLong);

        BigDecimal bdShort = NumberConversions.integerTypeToBigDecimal(shortVal, converter);
        assertEquals(BigDecimal.valueOf(7L), bdShort);

        BigDecimal bdByte = NumberConversions.integerTypeToBigDecimal(byteVal, converter);
        assertEquals(BigDecimal.valueOf(2L), bdByte);
    }
}
