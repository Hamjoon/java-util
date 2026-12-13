package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Locale;

/**
 * Fixed test for {@link LocaleConversions#toString(Object, Converter)}.
 * The original test used the wrong argument order for {@link Converter#convert(Object, Class)}.
 * This version corrects the order and adds the missing import.
 */
public class LocaleConversions_toString_1_STest {

    @Test
    public void testToString() {
        // ----- 1. Locale instance conversion -----
        Locale localeFull = new Locale("en", "US", "WIN");
        Locale localeCountryOnly = new Locale("de", "DE");
        Locale localeLanguageOnly = new Locale("fr");

        // Converter is not needed for Locale objects; passing a mock to ensure it is not used.
        Converter mockConverter = Mockito.mock(Converter.class);

        assertEquals("en_US_WIN", LocaleConversions.toString(localeFull, mockConverter));
        assertEquals("de_DE", LocaleConversions.toString(localeCountryOnly, mockConverter));
        assertEquals("fr", LocaleConversions.toString(localeLanguageOnly, mockConverter));

        // Verify that the mock converter was never invoked for Locale inputs.
        Mockito.verifyNoInteractions(mockConverter);

        // ----- 2. Non‑Locale object conversion (delegation to Converter) -----
        Integer number = 12345;
        Converter delegatingConverter = Mockito.mock(Converter.class);
        // Correct argument order: source object first, target class second.
        Mockito.when(delegatingConverter.convert(number, String.class)).thenReturn("12345");

        String result = LocaleConversions.toString(number, delegatingConverter);
        assertEquals("12345", result);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(delegatingConverter, Mockito.times(1))
               .convert(number, String.class);
    }
}
