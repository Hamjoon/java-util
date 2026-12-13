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
        // 1. Direct conversion from a Number – should not use the Converter.
        assertEquals("Integer value should be returned unchanged", 5,
                NumberConversions.toInt(Integer.valueOf(5), null));

        // 2. Conversion from a numeric String – should be parsed.
        assertEquals("String numeric value should be parsed", 10,
                NumberConversions.toInt("10", null));

        // 3. Null input – should return the default int value 0.
        assertEquals("Null should be converted to 0", 0,
                NumberConversions.toInt(null, null));

        // 4. Conversion of an unsupported type – the supplied Converter must be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();

        // The mock is programmed to return Integer 7 when asked to convert the unknown object.
        Mockito.when(mockConverter.convert(unknown, Integer.class)).thenReturn(7);

        int converted = NumberConversions.toInt(unknown, mockConverter);
        assertEquals("Converter should supply the int value", 7, converted);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Integer.class);
    }
}
