package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter and a custom object that will be delegated to the converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Float.class)).thenReturn(9.9f);

        // Act – conversion of a non‑String object should be delegated to the converter
        Float fromCustom = StringConversions.toFloat(customObject, mockConverter);
        // Assert – the mock's value is returned
        assertEquals(Float.valueOf(9.9f), fromCustom);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObject, Float.class);

        // Act – conversion of a numeric String should be handled directly (no converter call)
        String numericString = "12.34";
        Float fromString = StringConversions.toFloat(numericString, mockConverter);
        // Assert – value is correctly parsed
        assertEquals(12.34f, fromString, 0.0001f);
        // Verify that the converter was not invoked for the String case
        Mockito.verifyNoMoreInteractions(mockConverter);

        // Act – conversion of null should yield null
        Float fromNull = StringConversions.toFloat(null, mockConverter);
        // Assert – null result
        assertNull(fromNull);
    }
}
