package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocaleConversions_toString_1_STest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1) When the source object is a Locale the method must return the
        //    Locale's language‑tag representation (Locale.toLanguageTag()) and
        //    must NOT delegate to the supplied Converter.
        // -----------------------------------------------------------------
        Locale locale = new Locale("en", "US");
        Converter mockConverter = mock(Converter.class);
        // any call to the mock would be a test failure – we make it return a
        // distinctive value just in case the implementation is wrong.
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("WRONG");

        String localeResult = LocaleConversions.toString(locale, mockConverter);
        // LocaleConversions uses Locale.toLanguageTag(), which yields "en-US"
        assertEquals("Locale conversion should use Locale.toLanguageTag()", locale.toLanguageTag(), localeResult);
        // Verify that the mock was never used for a Locale instance.
        verify(mockConverter, never()).convert(any(), eq(String.class));

        // -----------------------------------------------------------------
        // 2) For a non‑Locale object the method must delegate to the Converter
        //    and return whatever the Converter supplies.
        // -----------------------------------------------------------------
        Integer number = 42;
        when(mockConverter.convert(number, String.class)).thenReturn("42");

        String numberResult = LocaleConversions.toString(number, mockConverter);
        assertEquals("Non‑Locale conversion should be delegated to the Converter", "42", numberResult);
        // Verify that the conversion was performed exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(number, String.class);
    }
}
