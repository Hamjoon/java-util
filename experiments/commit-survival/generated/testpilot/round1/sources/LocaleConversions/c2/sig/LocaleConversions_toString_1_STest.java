package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocaleConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter that pretends to convert any object to the string "converted"
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // Act & Assert 1: when the source object is already a String, it should be returned unchanged
        String alreadyString = "alreadyString";
        String result1 = LocaleConversions.toString(alreadyString, mockConverter);
        assertEquals("The original string should be returned unchanged", alreadyString, result1);
        // The converter must not be invoked for a String input
        verify(mockConverter, never()).convert(any(), any());

        // Act & Assert 2: when the source object is not a String, the converter should be used
        Integer number = 123;
        String result2 = LocaleConversions.toString(number, mockConverter);
        assertEquals("The converter's result should be returned for non‑String input", "converted", result2);
        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(number, String.class);
    }
}
