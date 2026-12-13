package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Locale;

public class LocaleConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // 1. When the source object is a Locale, the method should return the Locale's string representation
        String localeResult = LocaleConversions.toString(Locale.US, null);
        assertEquals("en_US", localeResult);

        // 2. When the source object is NOT a Locale, the method should delegate to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(String.class), Mockito.eq(42))).thenReturn("42");

        String nonLocaleResult = LocaleConversions.toString(42, mockConverter);
        assertEquals("42", nonLocaleResult);

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(String.class, 42);
    }
}
