package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_floatToString_11_STest {

    @Test
    public void testFloatToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Float floatValue = 3.14f;
        Double doubleValue = 2.718;
        Object customObj = new Object();

        // Stub the converter for the custom object case
        Mockito.when(mockConverter.convert(Mockito.eq(customObj), Mockito.eq(String.class)))
               .thenReturn("customString");

        // Act & Assert for Float
        String resultFloat = NumberConversions.floatToString(floatValue, mockConverter);
        assertEquals("3.14", resultFloat);

        // Act & Assert for Double
        String resultDouble = NumberConversions.floatToString(doubleValue, mockConverter);
        assertEquals("2.718", resultDouble);

        // Act & Assert for a non‑numeric object – should delegate to the converter
        String resultCustom = NumberConversions.floatToString(customObj, mockConverter);
        assertEquals("customString", resultCustom);
        Mockito.verify(mockConverter).convert(customObj, String.class);
    }
}
