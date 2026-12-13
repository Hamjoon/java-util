package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 */
public class NumberConversions_toDoubleZero_13_STest {

    @Test
    public void testToDoubleZero() {
        // Arrange – create a mock Converter (the method should not need to use it)
        Converter converter = Mockito.mock(Converter.class);

        // 1) Numeric string – the method parses the string itself, not via the converter
        Double fromNumericString = NumberConversions.toDoubleZero("123.45", converter);
        assertEquals(Double.valueOf(123.45), fromNumericString);

        // 2) Null input – should return 0.0 without invoking the converter
        Double fromNull = NumberConversions.toDoubleZero(null, converter);
        assertEquals(Double.valueOf(0.0), fromNull);
        // No interaction with the converter for a null value
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Double.class));

        // 3) Non‑numeric string – the method must swallow the parsing error and return 0.0
        Double fromBadString = NumberConversions.toDoubleZero("abc", converter);
        assertEquals(Double.valueOf(0.0), fromBadString);

        // Verify that the converter was never called for any of the cases
        Mockito.verifyNoInteractions(converter);
    }
}
