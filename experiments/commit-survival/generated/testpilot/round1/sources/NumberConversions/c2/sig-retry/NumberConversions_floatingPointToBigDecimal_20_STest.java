package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class NumberConversions_floatingPointToBigDecimal_20_STest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // ----- Double ----- 
        Double d = 123.456;
        // NumberConversions uses BigDecimal.valueOf(double) which creates a BigDecimal from the
        // exact decimal representation of the double value, equivalent to new BigDecimal(Double.toString(d))
        BigDecimal expectedFromDouble = new BigDecimal("123.456");
        BigDecimal resultFromDouble = NumberConversions.floatingPointToBigDecimal(d, null);
        assertEquals(expectedFromDouble, resultFromDouble);

        // ----- Float ----- 
        Float f = 78.9f;
        // NumberConversions creates a BigDecimal directly from the float value (new BigDecimal(f)),
        // which yields the binary‑floating‑point representation 78.9000015258789.
        // The test must therefore expect that exact value.
        BigDecimal expectedFromFloat = new BigDecimal(f);
        BigDecimal resultFromFloat = NumberConversions.floatingPointToBigDecimal(f, null);
        assertEquals(expectedFromFloat, resultFromFloat);

        // ----- BigDecimal (should be returned unchanged) ----- 
        BigDecimal original = new BigDecimal("10.01");
        BigDecimal resultFromBigDecimal = NumberConversions.floatingPointToBigDecimal(original, null);
        assertSame(original, resultFromBigDecimal);

        // ----- Non‑floating type – delegate to Converter ----- 
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "42";
        BigDecimal converted = new BigDecimal("42");
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(converted);

        BigDecimal resultFromString = NumberConversions.floatingPointToBigDecimal(source, mockConverter);
        assertEquals(converted, resultFromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigDecimal.class);
    }
}
