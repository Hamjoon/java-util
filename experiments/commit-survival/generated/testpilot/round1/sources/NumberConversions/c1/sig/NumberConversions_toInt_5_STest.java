package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toInt(Object, Converter)}.
 */
public class NumberConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of a Number – the Converter must NOT be used.
        // -----------------------------------------------------------------
        Converter numberMock = Mockito.mock(Converter.class);
        Long longValue = 123L;

        int intFromNumber = NumberConversions.toInt(longValue, numberMock);
        assertEquals("A Long should be converted to its int value", 123, intFromNumber);

        // Verify that the mock Converter was never invoked for a plain Number.
        Mockito.verify(numberMock, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Integer.class));

        // -----------------------------------------------------------------
        // 2. Conversion of an arbitrary object – the Converter SHOULD be used.
        // -----------------------------------------------------------------
        Object customObject = new Object();
        Converter customMock = Mockito.mock(Converter.class);
        // Simulate the Converter returning the Integer 42 for this object.
        Mockito.when(customMock.convert(customObject, Integer.class)).thenReturn(42);

        int intFromCustom = NumberConversions.toInt(customObject, customMock);
        assertEquals("The mock Converter should supply the int value", 42, intFromCustom);

        // Verify that the Converter was called exactly once with the expected arguments.
        Mockito.verify(customMock, Mockito.times(1))
               .convert(customObject, Integer.class);
    }
}
