package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
public class NumberConversions_toDouble_12_STest {

    @Test
    public void testToDouble() {
        // 1. Direct conversion of a Number should return its double value without invoking the Converter.
        double fromInt = NumberConversions.toDouble(Integer.valueOf(5), null);
        assertEquals(5.0, fromInt, 0.0);

        double fromDouble = NumberConversions.toDouble(Double.valueOf(2.5), Mockito.mock(Converter.class));
        assertEquals(2.5, fromDouble, 0.0);

        // Verify that the mock Converter was never called for a Number input.
        Converter numberMock = Mockito.mock(Converter.class);
        NumberConversions.toDouble(Long.valueOf(10L), numberMock);
        Mockito.verifyZeroInteractions(numberMock);

        // 2. When the source object is not a Number, the provided Converter should be used.
        Converter stringMock = Mockito.mock(Converter.class);
        Mockito.when(stringMock.convert("abc", Double.class)).thenReturn(123.45);

        double fromString = NumberConversions.toDouble("abc", stringMock);
        assertEquals(123.45, fromString, 0.0);

        // Verify that the Converter was called exactly once with the expected arguments.
        Mockito.verify(stringMock).convert("abc", Double.class);
    }
}
