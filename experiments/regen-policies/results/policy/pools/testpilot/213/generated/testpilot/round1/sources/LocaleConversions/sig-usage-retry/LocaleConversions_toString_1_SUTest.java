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
        // language only
        Locale languageOnly = new Locale("fr");
        assertEquals("fr", LocaleConversions.toString(languageOnly, null));

        // language + country
        Locale languageCountry = new Locale("en", "US");
        assertEquals("en_US", LocaleConversions.toString(languageCountry, null));

        // language + country + variant
        Locale fullLocale = new Locale("en", "US", "POSIX");
        assertEquals("en_US_POSIX", LocaleConversions.toString(fullLocale, null));

        // null input should return null (no NPE)
        assertNull(LocaleConversions.toString(null, null));

        // Ensure a provided Converter is not invoked for Locale conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals("en_US", LocaleConversions.toString(languageCountry, mockConverter));
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);
    }
}
