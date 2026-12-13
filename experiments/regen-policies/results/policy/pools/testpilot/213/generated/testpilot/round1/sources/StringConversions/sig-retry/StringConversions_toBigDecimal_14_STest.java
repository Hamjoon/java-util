package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // null input should return BigDecimal.ZERO (as per current implementation)
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal(null, null));

        // String input should be parsed to a BigDecimal
        BigDecimal fromString = StringConversions.toBigDecimal("123.45", null);
        assertEquals(new BigDecimal("123.45"), fromString);

        // Integer input should be converted to a BigDecimal with the same numeric value
        BigDecimal fromInteger = StringConversions.toBigDecimal(Integer.valueOf(10), null);
        assertEquals(new BigDecimal("10"), fromInteger);

        // If the input is already a BigDecimal, an equal value should be returned
        BigDecimal original = new BigDecimal("99.99");
        BigDecimal fromBigDecimal = StringConversions.toBigDecimal(original, null);
        assertEquals(original, fromBigDecimal);

        // For an unsupported type, the provided Converter should be invoked
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, BigDecimal.class))
               .thenReturn(new BigDecimal("777"));
        BigDecimal fromCustom = StringConversions.toBigDecimal(customObject, mockConverter);
        assertEquals(new BigDecimal("777"), fromCustom);
        Mockito.verify(mockConverter).convert(customObject, BigDecimal.class);
    }
}
