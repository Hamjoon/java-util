package com.cedarsoftware.util.convert;

import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocaleConversions_toString_1_STest {

    @Test
    public void testToStringWithLocale() {
        // Arrange: a mock Converter that should never be called for a Locale input
        Converter mockConverter = mock(Converter.class);

        // Act: convert a Locale instance
        Locale locale = Locale.US;
        String result = LocaleConversions.toString(locale, mockConverter);

        // Assert: the result should be the Locale's string representation and the converter untouched
        assertEquals("Locale should be converted to its string representation", locale.toString(), result);
        verify(mockConverter, never()).convert(any(), any());
    }

    @Test
    public void testToStringWithNonLocale() {
        // Arrange: a mock Converter that pretends to convert any object to the string "converted"
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // Act: convert a non‑Locale object (e.g., Integer)
        Integer number = 123;
        String result = LocaleConversions.toString(number, mockConverter);

        // Assert: the converter's result should be returned
        assertEquals("The converter's result should be returned for non‑Locale input", "converted", result);
        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(number, String.class);
    }
}
