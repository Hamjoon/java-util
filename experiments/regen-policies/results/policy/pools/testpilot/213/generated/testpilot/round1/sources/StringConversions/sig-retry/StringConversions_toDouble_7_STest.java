package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toDouble(Object, Converter)}.
 */
public class StringConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // 1. Convert a numeric String
        Double fromString = StringConversions.toDouble("123.45", null);
        assertEquals(Double.valueOf(123.45), fromString);

        // 2. Convert an integer String
        Double fromIntString = StringConversions.toDouble("10", null);
        assertEquals(Double.valueOf(10.0), fromIntString);

        // 3. Convert a Number (Integer) via a custom Converter
        Converter intConverter = Mockito.mock(Converter.class);
        Integer intValue = Integer.valueOf(7);
        Mockito.when(intConverter.convert(intValue, Double.class)).thenReturn(Double.valueOf(7.0));

        Double fromInteger = StringConversions.toDouble(intValue, intConverter);
        assertEquals(Double.valueOf(7.0), fromInteger);
        Mockito.verify(intConverter).convert(intValue, Double.class);

        // 4. Use a custom Converter for an otherwise unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Double.class)).thenReturn(Double.valueOf(42.0));

        Double fromCustom = StringConversions.toDouble(customObject, mockConverter);
        assertEquals(Double.valueOf(42.0), fromCustom);

        // Verify that the mock converter was actually invoked for the custom object
        Mockito.verify(mockConverter).convert(customObject, Double.class);
    }
}
