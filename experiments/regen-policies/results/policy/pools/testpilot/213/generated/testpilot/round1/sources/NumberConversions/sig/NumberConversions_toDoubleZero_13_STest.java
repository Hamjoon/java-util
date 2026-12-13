package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 */
public class NumberConversions_toDoubleZero_13_STest {

    @Test
    public void testToDoubleZero() {
        // Arrange – create a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // 1) Numeric string – the converter should return the parsed Double
        Mockito.when(converter.convert("123.45", Double.class)).thenReturn(123.45);
        Double fromNumericString = NumberConversions.toDoubleZero("123.45", converter);
        assertEquals(Double.valueOf(123.45), fromNumericString);

        // 2) Null input – should return 0.0 without invoking the converter
        Double fromNull = NumberConversions.toDoubleZero(null, converter);
        assertEquals(Double.valueOf(0.0), fromNull);
        // No interaction with the converter for a null value
        Mockito.verify(converter, Mockito.never()).convert(Mockito.isNull(), Mockito.eq(Double.class));

        // 3) Non‑numeric string – the converter throws; method must swallow the exception and return 0.0
        Mockito.when(converter.convert("abc", Double.class))
               .thenThrow(new IllegalArgumentException("Cannot convert"));
        Double fromBadString = NumberConversions.toDoubleZero("abc", converter);
        assertEquals(Double.valueOf(0.0), fromBadString);

        // Verify that the converter was called exactly for the two non‑null cases
        Mockito.verify(converter).convert("123.45", Double.class);
        Mockito.verify(converter).convert("abc", Double.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
